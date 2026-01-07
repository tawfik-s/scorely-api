// firebase-messaging-sw.js

// Import and initialize the Firebase SDKs you need
// Using compat versions to match your mockclient.html
importScripts('https://www.gstatic.com/firebasejs/10.12.2/firebase-app-compat.js');
importScripts('https://www.gstatic.com/firebasejs/10.12.2/firebase-messaging-compat.js');

// Your Firebase project configuration
// IMPORTANT: Use the SAME config object you used in mockclient.html
const firebaseConfig = {
  apiKey: 'AIzaSyDXGzpfiO2M8D1ujN0DjY5ZT0SD6Ng08pQ',
  authDomain: 'escore-63cc9.firebaseapp.com',
  projectId: 'escore-63cc9',
  storageBucket: 'escore-63cc9.firebasestorage.app',
  messagingSenderId: '432399984097',
  appId: '1:432399984097:web:e75504f1eb000d427d1ea0',
  // measurementId is not needed in the service worker
};

// Initialize Firebase
firebase.initializeApp(firebaseConfig);

// Retrieve an instance of Firebase Messaging for the service worker
const messaging = firebase.messaging();

// --- ADD THIS BLOCK FOR IMMEDIATE ACTIVATION ---
self.addEventListener('activate', event => {
  console.log('[firebase-messaging-sw.js] Activated. Claiming clients...');
  event.waitUntil(clients.claim()); // This line ensures the SW takes control immediately
});
// --- END ADDED BLOCK ---

// Optional: Handle background messages (you might want to add this later for real apps)
// messaging.onBackgroundMessage((payload) => {
//   console.log('[firebase-messaging-sw.js] Received background message ', payload);
//   // Customize notification here
//   const notificationTitle = 'Background Message Title';
//   const notificationOptions = {
//     body: 'Background Message body.',
//     icon: '/firebase-logo.png' // Example icon
//   };
//   self.registration.showNotification(notificationTitle, notificationOptions);
// });

console.log('Firebase Messaging Service Worker loaded.');
