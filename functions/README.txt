GaminoReward Firebase Functions – Setup rapido

Prerequisiti
- Node 20+, Firebase CLI (firebase-tools), progetto Firebase collegato a Google Cloud.
- Service Account con ruolo "Service Account Token Creator" e accesso Android Publisher API.
- GOOGLE_APPLICATION_CREDENTIALS impostata verso la chiave JSON del service account (in locale o su Cloud Functions).

RTDN (Real-time Developer Notifications)
1) In Google Play Console → Monetization setup → Real-time developer notifications
   - Crea un topic Pub/Sub (es: projects/YOUR_GCP_PROJECT/topics/play-rtdn)
   - Concedi al service account di Cloud Functions la sottoscrizione al topic
   - Inserisci il topic nella Play Console
2) In functions/src/index.ts assicurati che il topic corrisponda (play-rtdn) o cambia nel codice e in Play.

Verifica abbonamenti (Subscriptions v2)
- Usiamo googleapis androidpublisher v3 → purchases.subscriptionsv2.get(token, packageName)
- Recuperiamo obfuscatedExternalAccountId (mappato al uid passato come obfuscatedAccountId nel BillingFlow) e expiry.
- Aggiorniamo users/{uid}.premiumActive=true e premiumExpireAt.

Deploy
- Imposta .firebaserc con il tuo projectId
- cd functions && npm install && npm run build
- firebase deploy --only functions,firestore:rules

Dove trovo il projectId?
- Firebase Console → Project settings → Project ID
- Oppure: gcloud config get-value project
- Oppure nel file .firebaserc (sostituisci YOUR_FIREBASE_PROJECT_ID)
