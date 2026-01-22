var exec = require('cordova/exec');

var SecondScreen = {

  register: function (callback) {
    exec(
      function (data) {
        let event = data;

        try {
          if (typeof data === 'string') {
            event = JSON.parse(data);
          }
        } catch (e) {
          console.warn('[SecondScreenPlugin] parse error', data);
        }

        callback(event);
      },
      function (err) {
        console.error('[SecondScreenPlugin]', err);
      },
      'SecondScreenPlugin',
      'register',
      []
    );
  },

  sendToMain: function (message) {
    exec(
      null,
      null,
      'SecondScreenPlugin',
      'sendToMain',
      [message]
    );
  },

  isConnected: function (success) {
    exec(
      success,
      null,
      'SecondScreenPlugin',
      'isConnected',
      []
    );
  }
};

module.exports = SecondScreen;

// var exec = require('cordova/exec');

// var SecondScreen = {
//   register: function (callback) {
//     exec(
//       function (data) {
//         let event = data;

//         try {
//           if (typeof data === 'string') {
//             event = JSON.parse(data);
//           }
//         } catch (e) {
//           console.warn('[SecondScreenPlugin] parse error', data);
//         }

//         callback(event);
//       },
//       function (err) {
//         console.error('[SecondScreenPlugin]', err);
//       },
//       'SecondScreenPlugin',
//       'register',
//       []
//     );
//   },

//   sendToMain: function (message) {
//     exec(
//       null,
//       null,
//       'SecondScreenPlugin',
//       'sendToMain',
//       [message]
//     );
//   },

//   isConnected: function (success) {
//     exec(
//       success,
//       null,
//       'SecondScreenPlugin',
//       'isConnected',
//       []
//     );
//   }
// };

// module.exports = SecondScreen;
