package com.example.exporter

import com.example.dialogs.DialogProject

object IntegrationGuideGenerator {

    fun generate(project: DialogProject): String {
        val pkg = project.exportConfig.targetPackage.trim()
        val pkgPath = pkg.replace('.', '/')
        val cls = project.exportConfig.className.trim()
        val prefix = XmlResourceGenerator.sanitizePrefix(project.exportConfig.resourcePrefix)

        return """
============================================================
DIALOGE MAKARE — INTEGRATION GUIDE (APKTool / MT Manager)
============================================================

Project Name      : ${project.name}
Dialog Type       : ${project.dialogType.displayName}
Target Package    : $pkg
Dialog Class      : $pkg.$cls
Manager Entry     : $pkg.DialogManager
Resource Prefix   : $prefix

------------------------------------------------------------
1. EXPORTED ZIP FOLDER STRUCTURE
------------------------------------------------------------
Dialog_Export/
├── smali/$pkgPath/
│   ├── DialogManager.smali
│   ├── $cls.smali
│   ├── ClickListener.smali
│   └── OnDialogActionListener.smali
├── res/
│   ├── layout/${prefix}layout.xml
│   ├── drawable/ (${prefix}* shapes, selectors, clipped images)
│   └── values/${prefix}colors.xml
├── assets/
├── integration/INTEGRATION.txt
└── dialog_project.json

------------------------------------------------------------
2. WHERE TO PLACE SMALI CLASSES
------------------------------------------------------------
Copy the generated `smali/$pkgPath/` folder into your decompiled APK's
smali directory (`smali/` or `smali_classes2/` if `smali/` is full):

  smali/$pkgPath/DialogManager.smali
  smali/$pkgPath/$cls.smali
  smali/$pkgPath/ClickListener.smali
  smali/$pkgPath/OnDialogActionListener.smali

------------------------------------------------------------
3. WHERE TO PLACE XML LAYOUTS & DRAWABLES
------------------------------------------------------------
1. Copy `res/layout/${prefix}layout.xml` into your APK's `res/layout/`.
2. Copy all files inside `res/drawable/` into your APK's `res/drawable/`.
   All files use your prefix `$prefix` to avoid overwriting existing files.
3. Component IDs in `${prefix}layout.xml` use strict container clipping:
   - `${prefix}dialog_root` / `${prefix}dialog_background`
   - `${prefix}title_container` / `${prefix}title_background` / `${prefix}title_text`
   - `${prefix}message_container` / `${prefix}message_background` / `${prefix}message_text`
   - `${prefix}positive_button` / `${prefix}negative_button` / `${prefix}neutral_button`

------------------------------------------------------------
4. HOW TO MERGE COLORS & VALUES
------------------------------------------------------------
Copy `res/values/${prefix}colors.xml` into `res/values/` (or merge its `<color>`
entries into your target APK's `res/values/colors.xml` without removing existing colors).
NOTE: The generated Smali resolves layout and view IDs dynamically via
`Resources.getIdentifier(...)`, so you do NOT need to manually patch `public.xml`
or hardcode `0x7f...` IDs before rebuilding!

------------------------------------------------------------
5. HOW TO INVOKE THE DIALOG FROM AN ACTIVITY
------------------------------------------------------------
Open your target Activity Smali file (for example `MainActivity.smali`),
locate `onCreate(Landroid/os/Bundle;)V` or your button `onClick(Landroid/view/View;)V`,
and insert:

    # p0 is the Activity (Context)
    invoke-static {p0}, L$pkgPath/DialogManager;->show(Landroid/content/Context;)Landroid/app/Dialog;

To receive button or input callbacks, implement `L$pkgPath/OnDialogActionListener;`
in a helper class and pass it to:

    invoke-static {p0, v0}, L$pkgPath/DialogManager;->show(Landroid/content/Context;L$pkgPath/OnDialogActionListener;)Landroid/app/Dialog;

------------------------------------------------------------
6. HOW TO REBUILD THE TARGET APK
------------------------------------------------------------
1. Save all merged files in MT Manager or your APKTool working directory.
2. Recompile the APK:
   apktool b <decompiled_folder> -o rebuilt.apk
3. Sign the rebuilt APK (v1 + v2/v3) using MT Manager or `apksigner`.
4. Install on device and trigger the Activity/method.

------------------------------------------------------------
7. TROUBLESHOOTING
------------------------------------------------------------
- Resources${'$'}NotFoundException:
  Verify `${prefix}layout.xml` and all `${prefix}*` drawables/colors were copied
  into `res/` and the APK was recompiled cleanly.
- NoClassDefFoundError / VerifyError:
  Check that all `.smali` files (`DialogManager`, `$cls`, `ClickListener`,
  `OnDialogActionListener`) are inside `smali/$pkgPath/` and not moved to another folder.
- Dex 65K Method Limit:
  If `smali/` exceeds 65,536 methods, place `$pkgPath/` into `smali_classes2/`.
""".trimStart()
    }
}
