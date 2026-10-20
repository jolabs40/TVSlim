# Catalogue sources

TV Slim's catalogue lives in `TVSlim/core/src/main/assets/`: `catalogue.json` holds the structure and the English texts, `catalogue-fr.json` the French ones. Every name and description is written for TV Slim. What the sources below provide is facts: package names, the devices they were seen on, and what happened when someone disabled them.

Entries marked `"eprouve": false` (shown as *Not tested*) were described from that work and never disabled by TV Slim itself. They can be disabled one by one, and no profile checks them, with one exception. An advertising, telemetry or store demo entry with no known risk, or a low one, may carry `confirmations`: the number of models whose published list disables it, none of them keeping it, set from three models on. Shown as *Confirmed by others*, it can be checked by its profile.

TV Slim is not affiliated with any of these projects. If you maintain one of them and would rather not be listed, open an issue.

## Philips Google TV

An inventory TV Slim read, without changing anything, on a Philips Google TV TA1 (Android 14), and what the community publishes about these packages.

## Sony

- [sanshengai/sansheng-tv-adb](https://github.com/sanshengai/sansheng-tv-adb), `data/brands/sony.json` (MIT).
- The package list of Universal Android Debloater Next Generation (GPL-3.0): facts only.
- The skinny-bravia and ironshadow repositories, which carry no licence: facts only.

## cleanyourtv

[Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv), read at commit [`e247666`](https://github.com/Gathin23/cleanyourtv/tree/e2476661c4700d4ac996f885b663b160f66e38e4) on 20 October 2026: the 66 lists in `examples/<model>/debloat.txt`, one per model, from 25 brands. A line counts as disabled on that model; a commented line, or a warning in the list's header, as kept.

### Entries added (214)

- Google and AOSP: `android.autoinstalls.config.google.gtvpai`, `com.android.backupconfirm`, `com.android.gallery3d`, `com.android.hotwordenrollment.okgoogle`, `com.android.hotwordenrollment.xgoogle`, `com.android.htmlviewer`, `com.android.sharedstoragebackup`, `com.android.smspush`, `com.android.wallpaper.livepicker`, `com.google.android.adservices.api`, `com.google.android.apps.mediashell`, `com.google.android.apps.nbu.smartconnect.tv`, `com.google.android.apps.tachyon`, `com.google.android.apps.tv.netoscope`, `com.google.android.backdrop`, `com.google.android.ext.adservices.api`, `com.google.android.federatedcompute`, `com.google.android.leanbacklauncher.recommendations`, `com.google.android.music`, `com.google.android.ondevicepersonalization.services`, `com.google.android.speech.pumpkin`, `com.google.android.sss.authbridge`, `com.google.android.syncadapters.contacts`, `com.google.android.tv.assistant`, `com.google.android.tv.remotecontrol.logging`, `com.google.android.tvtutorials`.
- TCL and Thomson: `android.autoinstalls.config.tcl.device`, `com.tcl.MultiScreenInteraction_TV`, `com.tcl.UpdatePeripheral`, `com.tcl.android.webview`, `com.tcl.appmarket2`, `com.tcl.assistant`, `com.tcl.audioplayer`, `com.tcl.bi`, `com.tcl.bootadservice`, `com.tcl.browser`, `com.tcl.copydatatotv`, `com.tcl.hotelmenu`, `com.tcl.imageplayer`, `com.tcl.micmanager`, `com.tcl.miracast`, `com.tcl.notereminder`, `com.tcl.overseasappshow`, `com.tcl.smartlink.core`, `com.tcl.tv.plus`, `com.tcl.tv.tclchannel`, `com.tcl.tvweishi`, `com.tcl.versionUpdateApp`, `com.tcl.videoplayer`.
- Xiaomi: `android.autoinstalls.config.xiaomi.amelie`, `android.autoinstalls.config.xiaomi.mibox3`, `android.autoinstalls.config.xioami.dangal`, `com.duokan.factorytest`, `com.mitv.dream`, `com.mitv.gallery`, `com.mitv.tvhome.mitvplus`, `com.mitv.tvhome.oemtab`, `com.mitv.tvlock`, `com.mitv.upgrader`, `com.miui.tv.analytics`, `com.xiaomi.amazon.alexa`, `com.xiaomi.floatingframe`, `com.xiaomi.mi_connect_service`, `com.xiaomi.mimusic2`, `com.xiaomi.mitv.handbook`, `com.xiaomi.mitv.manualhelp`, `com.xiaomi.mitv.mediaexplorer`, `com.xiaomi.mitv.smartshare`, `com.xiaomi.mitv.tvmanager`, `com.xiaomi.statistic`, `com.xiaomi.tvqs.overseas.y24`, `com.xiaomi.wfdsinkhelperservice`, `com.xiaomo.tv.milegal`, `com.xm.webcontent`.
- Sony: `android.autoinstalls.config.sony.bravia`, `com.qterics.da.product`, `com.sony.dtv.QuickSetupCustomizer`, `com.sony.dtv.airplayapp`, `com.sony.dtv.assistantadapter`, `com.sony.dtv.b2b.vendorprotocol`, `com.sony.dtv.bivlinfo`, `com.sony.dtv.customersupport`, `com.sony.dtv.da.service`, `com.sony.dtv.demosupport`, `com.sony.dtv.demosystemsupport`, `com.sony.dtv.distancealert`, `com.sony.dtv.gestureapp`, `com.sony.dtv.launcherxcustomizer`, `com.sony.dtv.livingfit`, `com.sony.dtv.multiscreendemo`, `com.sony.dtv.networkapp.wifidirect`, `com.sony.dtv.sonytab`, `com.sony.dtv.tvlaunchercustomizer`, `com.sony.dtv.usercontext`, `com.sony.huey.dlna.module`, `com.sony.huey.dlna.renderersettings`, `com.sonyericsson.dlna`, `com.sonyericsson.idd.agent`, `screnmirroring.com`, `tv.samba.ssm.ui`.
- Philips (TP Vision): `com.zeasn.whalelive`, `org.droidtv.android.fitness`, `org.droidtv.candeebug`, `org.droidtv.dlna`, `org.droidtv.gel`, `org.droidtv.ipcontrol`, `org.droidtv.nettv.market`, `org.droidtv.nettvrecommender`, `org.droidtv.recommendation`, `org.droidtv.usagelogger`.
- Hisense and Vu (VIDAA): `android.autoinstalls.config.hisense.xiaoyushan`, `com.hisense.alexa`, `com.hisense.app.logreport`, `com.hisense.evservice`, `com.hisense.fte`, `com.hisense.hibrowser`, `com.hisense.hotelmode`, `com.hisense.myapplication`, `com.hisense.odinbrowser`, `com.hisense.remoteupgrade`, `com.hisense.service.message`, `com.hisense.storemode`, `com.hisense.tv.b2b`, `com.hisense.tv.hisremotenow`, `com.hisense.tv.ota`, `com.seraphic.browser`, `com.vidaa.oemtabcontentprovider`, `com.vt.alexa`, `com.vt.fte`, `com.vt.hishow`, `com.vt.storemode`, `com.vt.tv.b2b`, `com.vt.tv.calmanconnector`, `com.vt.tv.evservice`, `com.vt.tv.singlelisten`, `com.vt.tv.usbota`, `net.vidaatv.hisense.android.tv`.
- Changhong (CHiQ, RCA, BenQ, AiPro2K) and Hitachi: `android.autoinstalls.config.JVC`, `android.autoinstalls.config.homwee`, `com.cltv.fast`, `com.homwee.aipont`, `com.homwee.alexacontrol`, `com.homwee.chinstallapk`, `com.homwee.help`, `com.homwee.mmp.fileexplorer`, `com.homwee.mmp.imageplayer`, `com.homwee.mmp.screenshare`, `com.homwee.multiscreenshare`, `com.homwee.store`, `com.homwee.upgrade`, `com.mediatek.android.leanbacklauncher.partnercustomizer`, `fusion.android.tv.demo`, `tv.anoki.acr.anokiacroptin`, `tv.anoki.acr.controller`.
- Skyworth, SCBC, MOKA, and other Realtek or MediaTek sets: `android.autoinstalls.config.scbc.device`, `com.Smartdevice.emanual`, `com.apps.clear`, `com.apps.eshow`, `com.apps.esticker3`, `com.apps.ota`, `com.apps.wifihotspot`, `com.mediatek.androidbox`, `com.mediatek.dialservice`, `com.mediatek.tv.systemupdater`, `com.realtek.leanbacklauncher.partnercustomizer`, `com.seraphic.hbbtv.app`, `com.smartdevice.aftersale`, `com.smartdevice.dtv.icast`, `com.smartdevice.leanbacklauncher.customizer`, `com.smartdevice.recommendation`, `com.smartdevice.recordactivation`, `com.vewd.core.service`, `org.obs.mhegservice`.
- Panasonic, OnePlus and XGIMI: `android.autoinstalls.config.xgimi.xgimigalileo`, `com.heytap.olink`, `com.heytap.tv.assistant.oneplus`, `com.heytap.tv.btspeaker`, `com.heytap.tv.filebrowser`, `com.oneplus.tv.launcher`, `com.panasonic.demomode`, `com.panasonic.ehelp`, `com.panasonic.hotelmode`, `com.xgimi.atmosphere`, `com.xgimi.atvwifiverify`, `com.xgimi.bugreportsender`, `com.xgimi.burnin`, `com.xgimi.doubanfm`, `com.xgimi.filemanager`, `com.xgimi.gimiplayer`, `com.xgimi.minitvfactory`, `oneplus.smarthome`.
- Preinstalled streaming: `com.apple.atve.androidtv.appletv`, `com.apple.atve.sony.appletv`, `com.cbs.ott`, `com.disney.disneyplus`, `com.google.android.youtube.tvkids`, `com.google.android.youtube.tvunplugged`, `com.graymatrix.did`, `com.iqiyi.i18n.tv`, `com.jio.media.stb.ondemand`, `com.nousguide.android.rbtv`, `com.sonypicturescore`, `com.ted.android.tv`, `com.wbd.hbomax`, `com.wbd.stream`, `com.witsoftware.ir.vodafonetv`, `org.droidtv.nettvapp1814`, `org.droidtv.nettvapp20004410`, `org.droidtv.nettvapp4546`, `org.droidtv.nettvapp4633`, `org.droidtv.nettvapp4655`, `org.droidtv.nettvapp4932`, `org.droidtv.nettvapp5326`, `org.droidtv.nettvapp5512`.

### Entries whose risk or side effect changed (10)

`org.droidtv.eum`, `org.droidtv.aurora`, `org.droidtv.sunrise`, `org.droidtv.alhuewizard`, `org.droidtv.calmancalibrator`, `com.tcl.initsetup`, `com.tcl.factory.view`, `com.google.android.tvrecommendations`, `com.android.se`, `com.google.android.apps.tv.dreamx`.

### Protected packages (33)

`org.droidtv.xtv`, `com.google.android.leanbacklauncher.partnercustomizer`, `com.hisense.tv.smartsense`, `com.vt.tv.smartsense`, `com.vt.tv.smartsense.ui`, `com.vt.tv.aiot`, `com.hisense.tv.hitvinput`, `com.vt.tv.tvcenter`, `com.vt.tv.input`, `com.vt.source.external`, `com.tcl.system.server`, `com.tcl.tcl_bt_rcu_service`, `com.tcl.settings`, `com.tcl.sourcemananger`, `com.tcl.tvpassthrough`, `com.tcl.keycustomfunctionservice`, `com.tcl.framework.custom`, `com.mediatek.tvinput`, `com.mediatek.tv.service`, `com.mediatek.autopair`, `com.mediatek.wwtv.tvcenter`, `com.mediatek.hotkey.dispatcher`, `com.mitv.livetv`, `com.mitv.overseaservice`, `com.mi.bluetooth`, `com.sony.dtv.sonysystemservice`, `com.sony.dtv.tvapi`, `com.xgimi.autokst`, `com.xgimi.windowsystem`, `com.xgimi.tvinput`, `com.droidlogic.keystone`, `com.realtek.dtv`, `com.realtek.tv.atv`. `org.droidtv.xtv` was an entry until then.

### Licence

cleanyourtv is published under the MIT License:

```
MIT License

Copyright (c) 2026 Gathin

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
