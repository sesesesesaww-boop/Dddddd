const { onCall, HttpsError } = require('firebase-functions/v2/https');
const { defineSecret } = require('firebase-functions/params');
const { initializeApp } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');
const crypto = require('crypto');
initializeApp();
const ADMIN_PASSWORD = defineSecret('ADMIN_PASSWORD');
exports.adminLogin = onCall({ secrets: [ADMIN_PASSWORD], region: 'us-central1' }, async (request) => {
  const supplied = String(request.data?.password || '');
  const expected = ADMIN_PASSWORD.value();
  const a = Buffer.from(supplied, 'utf8'), b = Buffer.from(expected, 'utf8');
  if (a.length !== b.length || !crypto.timingSafeEqual(a, b)) throw new HttpsError('unauthenticated', 'Incorrect administrator password.');
  return { token: await getAuth().createCustomToken('admin', { role: 'admin' }) };
});
