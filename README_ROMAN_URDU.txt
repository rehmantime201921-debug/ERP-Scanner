MEGA SCAN - ANDROID APP (barcode scanner phone ke liye)
========================================================

YE APP KYA KARTI HAI
  - Phone ka camera medicine ka barcode padhta hai aur MEGA ERP computer ko bhej deta hai (same Wi-Fi par).
  - Computer par New Sale khula ho to medicine bill mein add ho jati hai. Naam, price aur stock phone par bhi nazar aata hai.
  - Barcode registered na ho to laal message aata hai.
  - App sirf aap ke apne network ke computer (192.168.x.x, 10.x.x.x, 172.16-31.x.x) se connect hoti hai.
  - (Invoice photo upload wali scan app alag cheez hai, ye wo nahi hai.)

APK BANANE KA ASAN TAREEQA (GitHub, free, computer par kuch install nahi karna)
  1. github.com par login karein. "New repository" dabayein. Naam: mega-scan-app. Private rakh sakte hain. "Create repository".
  2. Is zip ko extract karein. Folder ke ANDAR ka sab kuch (app, .github, build.gradle, settings.gradle, gradle.properties) repository mein
     upload karein: repository page par "uploading an existing file" > files/folders drag karein > "Commit changes".
     NOTE: ".github" folder zaroor upload ho. Agar na ho sake to Actions tab > "set up a workflow yourself" kholein, file ka naam
     build-apk.yml rakhein aur .github\workflows\build-apk.yml ka text paste karke "Commit" karein.
  3. Upar "Actions" tab kholein > left side "Build MEGA Scan APK" > "Run workflow" > hara "Run workflow" button.
     (Agar Actions band ho to "I understand my workflows, go ahead and enable them" dabayein.)
  4. 3-5 minute baad run ke aage hara tick aa jata hai. Us run par click karein. Neeche "Artifacts" mein "MEGA-Scan-APK" download karein.
     Download hui zip ke andar MEGA-Scan.apk hai.
  5. MEGA-Scan.apk ko phone mein bhej dein (WhatsApp / USB / Drive) aur kholein. Phone "unknown apps" ki permission mangega: Allow karein.
     Play Protect warning aaye to "Install anyway" dabayein (app apni hai, Play Store par nahi).
  Agar build mein laal cross aaye to us run ka error screenshot mujhe bhej dein.

  Dosra tareeqa: Android Studio mein is folder ko "Open" karein aur Build > Build APK(s).

PHONE PAR USE
  Computer: MEGA ERP > Settings > Mobile Scanner > ON karein (Windows permission maange to Yes). QR code nazar aata hai.
  Phone: MEGA Scan kholein > "Scan the QR code" > computer ki screen ka QR scan karein. Camera allow karein.
  (QR na chale to computer ka address aur 6-digit code khud type karein.)
  Phir computer par New Sale kholein aur medicine ka barcode scan karein.
  Pichli connection yaad rehti hai, agli baar app khulte hi scanner khul jata hai. Back dabane se connect screen par wapas aate hain.

WIFI NA HO TO CABLE SE
  Phone ko USB data cable se computer mein lagayein > phone Settings mein "USB tethering" ON karein > computer par Mobile Scanner page mein
  QR ke neeche list se naya network (Ethernet / USB, 192.168.42.x) chunein > app se QR scan karein.


NAYA: 'Find computer automatically' button - wifi na ho to USB tethering ON karke ye button dabayein, app computer khud dhoondh leti hai (pehli baar pairing code chahiye, baad mein khud connect).

AUTO UPDATE (naya)
  App ka screen wala hissa (start.html) GitHub Pages se khud update hota hai. Sirf docs folder ki file upload karein, phones par dobara APK install nahi karni.
  Aik baar: GitHub repo > Settings > Pages > Source: "Deploy from a branch" > Branch: main, Folder: /docs > Save.
  Phone par app internet milte hi naya screen download kar leti hai; internet na ho to purana saved screen chalta hai.


IPHONE PAR USE (naya) - koi app install nahi karni
  Iphone par APK nahi chalti, lekin same screen Safari mein chalti hai. Ye docs folder GitHub Pages par hota hai (upar "AUTO UPDATE" wala Pages setting).
  Tareeqa 1 (sab se asan):
    1. Computer par MEGA ERP > Settings > Mobile Scanner ON karein. QR code nazar aayega.
    2. iPhone ka normal Camera kholein aur us QR par rakhein. Upar link aayega, us par tap karein. Safari mein khulega.
    3. Safari "This connection is not private" kahe to: Show Details > "visit this website" > Visit Website. (Computer apna certificate banata hai, ye normal hai. Sirf pehli baar.)
    4. Camera ki permission Allow karein. Phir computer par New Sale kholein aur barcode scan karein.
  Tareeqa 2 (MEGA Scan screen se):
    1. Safari mein ye kholein: https://rehmantime201921-debug.github.io/ERP-Scanner/start.html
    2. "Scan the QR code" ya address + 6-digit code type karke Connect dabayein. Pichla computer browser yaad rakhta hai.
    3. Share button > "Add to Home Screen" se MEGA Scan ka icon home screen par aa jata hai (ye Safari mein hi khulta hai).
  iPhone par "Find computer automatically" nahi hota (wo sirf Android app mein hai). Wifi na ho to iPhone ka Personal Hotspot ON karein aur computer ko us se connect karein.
  Zaroori: iPhone aur computer same Wi-Fi par hon.
