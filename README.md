# SecondScreenPlugin

Cordova Plugin สำหรับแสดงผลหน้าจอที่สอง (Second Screen / Presentation API)

## Platform
- Android

## Install
```bash
cordova plugin add https://github.com/PreeDeer/SecondScreenPlugin.git

## Usage
cordova.plugins.SecondScreenPlugin.show(
  success => console.log(success),
  error => console.error(error)
);
