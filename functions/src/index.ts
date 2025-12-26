// Firebase Cloud Functions (TypeScript) – skeleton implementation
// Requires: npm install firebase-admin firebase-functions google-auth-library googleapis

import * as admin from 'firebase-admin'
import * as functions from 'firebase-functions'
import { google } from 'googleapis'

admin.initializeApp()
const db = admin.firestore()

// Helpers
const CONFIG = { DAILY_PREMIUM_XP_CAP: 100, PREMIUM_XP_BOOST_PCT: 0.10 }

function monthKey(d: Date = new Date()): string {
  return d.toISOString().slice(0,7).replace('-', '') // yyyyMM
}

// Google Play API client (ADC via GOOGLE_APPLICATION_CREDENTIALS)
async function androidPublisherClient() {
  const auth = await google.auth.getClient({ scopes: ['https://www.googleapis.com/auth/androidpublisher'] })
  return google.androidpublisher({ version: 'v3', auth })
}

async function resolveUidFromSubscription(packageName: string, purchaseToken: string): Promise<{uid?: string, expiry?: number}> {
  const publisher = await androidPublisherClient()
  // Subscriptions v2 (recommended)
  const resp = await publisher.purchases.subscriptionsv2.get({ packageName, token: purchaseToken })
  const item = resp.data
  // Extract obfuscatedExternalAccountId (uid) and expiry if present
  // See: https://developers.google.com/android-publisher/api-ref/rest/v3/purchases.subscriptionsv2/get
  const uid = (item as any)?.obfuscatedExternalAccountId as string | undefined
  // expiryTime from linkedPurchaseToken/lineItems. Use latest line item
  const expiry = Number((item as any)?.lineItems?.[0]?.expiryTime ?? 0)
  return { uid, expiry: isNaN(expiry) ? undefined : expiry }
}

// Callable to grant XP after a verified task (fase 1, proof minimale)
export const computeXP = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError('unauthenticated','Auth required')
  const uid = context.auth.uid

  // Validate payload
  const baseXp = Math.max(0, Math.min(500, Number(data.baseXp || 0)))
  if (baseXp <= 0) return { ok: true, delta: 0 }

  const userRef = db.collection('users').doc(uid)

  // Atomic transaction to apply premium boost with daily cap
  const result = await db.runTransaction(async tx => {
    const snap = await tx.get(userRef)
    const user = snap.data() || {}
    const premiumActive = !!user.premiumActive
    const todayKey = new Date().toISOString().slice(0,10) // yyyy-MM-dd

    const capsRef = userRef.collection('caps').doc(todayKey)
    const capSnap = await tx.get(capsRef)
    const used = capSnap.exists ? (capSnap.data()?.premiumXpUsed || 0) : 0

    const boost = premiumActive ? Math.floor(baseXp * CONFIG.PREMIUM_XP_BOOST_PCT) : 0
    const remaining = Math.max(0, CONFIG.DAILY_PREMIUM_XP_CAP - used)
    const appliedBoost = Math.min(boost, remaining)

    const delta = baseXp + appliedBoost
    const newXp = (user.xpMonth || 0) + delta

    tx.set(userRef, { xpMonth: newXp }, { merge: true })
    if (appliedBoost > 0) {
      tx.set(capsRef, { premiumXpUsed: used + appliedBoost, updatedAt: admin.firestore.FieldValue.serverTimestamp() }, { merge: true })
    }
    return { delta, appliedBoost }
  })

  return { ok: true, ...result }
})

// Scheduled function to build leaderboard
export const updateLeaderboard = functions.pubsub.schedule('every 24 hours').onRun(async () => {
  const month = monthKey()
  const usersSnap = await db.collection('users').select('xpMonth','completionRate').get()
  const entries = usersSnap.docs.map(d => ({ uid: d.id, xp: d.get('xpMonth')||0, tie: d.get('completionRate')||0 }))
  entries.sort((a,b)=> b.xp - a.xp || b.tie - a.tie)
  const batch = db.batch()
  const col = db.collection('leaderboard').doc(month).collection('entries')
  entries.slice(0, 1000).forEach((e, idx) => {
    batch.set(col.doc(e.uid), { xp: e.xp, tieBreak: e.tie, rank: idx+1 }, { merge: true })
  })
  await batch.commit()
  return null
})

// Real-time Developer Notifications (RTDN) via Pub/Sub
// Configure Google Play Developer > Monetization setup > RTDN to a Pub/Sub topic, then grant service account access.
export const playRtdnHandler = functions.pubsub.topic('play-rtdn').onPublish(async (message) => {
  const data = message.data ? Buffer.from(message.data, 'base64').toString() : '{}'
  let payload: any
  try { payload = JSON.parse(data) } catch { payload = {} }

  // Handle subscription notifications
  const subs = payload?.subscriptionNotification || payload?.subscriptionNotificationV2
  const packageName = payload?.packageName
  const purchaseToken = subs?.purchaseToken || payload?.purchaseToken

  if (!packageName || !purchaseToken) return

  try {
    const { uid, expiry } = await resolveUidFromSubscription(packageName, purchaseToken)
    if (!uid) return // cannot map without obfuscatedExternalAccountId

    const update: any = { premiumActive: true }
    if (expiry) update.premiumExpireAt = Number(expiry)
    await db.collection('users').doc(uid).set(update, { merge: true })
  } catch (e) {
    console.error('RTDN verification failed', e)
  }
})

// Optional HTTPS endpoint to manually verify a purchase token (for testing)
export const verifyPremiumToken = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError('unauthenticated','Auth required')
  const { packageName, purchaseToken } = data || {}
  if (!packageName || !purchaseToken) throw new functions.https.HttpsError('invalid-argument','Missing params')
  const { uid, expiry } = await resolveUidFromSubscription(packageName, purchaseToken)
  return { uid, expiry }
})
