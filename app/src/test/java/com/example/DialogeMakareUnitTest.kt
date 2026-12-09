package com.example

import com.example.application.CategoryRegistry
import com.example.dialogs.BackgroundMode
import com.example.dialogs.BgImagePosition
import com.example.dialogs.ComponentImageConfig
import com.example.dialogs.DialogProject
import com.example.dialogs.DialogType
import com.example.dialogs.DialogTypeRegistry
import com.example.dialogs.DimensionMode
import com.example.dialogs.GeneratedArtifact
import com.example.dialogs.IconPreset
import com.example.dialogs.ImagePosition
import com.example.dialogs.ImageScaleOption
import com.example.dialogs.TemplateLibrary
import com.example.exporter.ExportValidator
import com.example.exporter.IntegrationGuideGenerator
import com.example.exporter.SmaliGenerator
import com.example.exporter.SmaliValidator
import com.example.exporter.XmlResourceGenerator
import com.example.utilities.ColorUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DialogeMakareUnitTest {

    @Test
    fun `all 16 dialog types categories and templates are registered and valid`() {
        assertEquals(16, DialogType.entries.size)
        assertEquals(16, CategoryRegistry.categories.size)
        assertEquals(10, TemplateLibrary.templates.size)

        DialogType.entries.forEach { type ->
            val project = DialogTypeRegistry.createDefaultProject(type)
            val errors = ExportValidator.validate(project)
            assertTrue("Validation errors for $type: $errors", errors.isEmpty())
            val activityClass = CategoryRegistry.activityFor(type)
            assertTrue(activityClass.name.startsWith("com.example.editor.activities."))
        }

        TemplateLibrary.templates.forEach { tpl ->
            val project = tpl.projectFactory()
            val errors = ExportValidator.validate(project)
            assertTrue("Validation errors for template ${tpl.name}: $errors", errors.isEmpty())
        }
    }

    @Test
    fun `smali generator produces valid smali with standalone ClickListener and outline clipping`() {
        DialogType.entries.forEach { type ->
            val project = DialogTypeRegistry.createDefaultProject(type)
            val smaliFiles = SmaliGenerator.generate(project)
            assertTrue(smaliFiles.any { it.relativePath.endsWith("/DialogManager.smali") })
            assertTrue(smaliFiles.any { it.relativePath.endsWith("/${project.exportConfig.className}.smali") })
            assertTrue(smaliFiles.any { it.relativePath.endsWith("/ClickListener.smali") })
            assertTrue(smaliFiles.any { it.relativePath.endsWith("/OnDialogActionListener.smali") })

            val crossErrors = SmaliValidator.validateProjectSmali(smaliFiles)
            assertTrue("Smali validation errors for $type: $crossErrors", crossErrors.isEmpty())

            val mainSmali = smaliFiles.first { it.relativePath.endsWith("/${project.exportConfig.className}.smali") }.content
            assertTrue(mainSmali.contains("enableOutlineClip"))
            assertTrue(mainSmali.contains("setClipToOutline"))
        }
    }

    @Test
    fun `component background images stay strictly contained in component XML containers`() {
        val tempPng = File.createTempFile("dm_component_test", ".png").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }
        try {
            val base = DialogTypeRegistry.createDefaultProject(DialogType.CUSTOM)
            val compCfg = ComponentImageConfig(
                enabled = true,
                imagePath = tempPng.absolutePath,
                scaleType = ImageScaleOption.FIT_XY,
                scalePercent = 120,
                position = BgImagePosition.TOP,
                offsetXdp = 6,
                offsetYdp = -4,
                alphaPercent = 85,
                cornerRadiusDp = 14f,
                overlayColor = "#FF0F172A",
                overlayOpacityPercent = 35
            )
            val updated = base.copy(
                widthMode = DimensionMode.MATCH,
                backgroundMode = BackgroundMode.PNG_IMAGE,
                bgImagePath = tempPng.absolutePath,
                dialogBgImage = compCfg,
                titleBgImage = compCfg,
                messageBgImage = compCfg,
                imageContainerBgImage = compCfg,
                customContentBgImage = compCfg,
                imageConfig = base.imageConfig.copy(
                    visible = true,
                    presetIcon = IconPreset.STUDIO,
                    position = ImagePosition.ABOVE_BUTTONS
                ),
                positiveButton = base.positiveButton.copy(enabled = true, strokeWidthDp = 2f, bgImage = compCfg),
                negativeButton = base.negativeButton.copy(enabled = true, bgImage = compCfg)
            )
            assertTrue(ExportValidator.validate(updated).isEmpty())

            val xmlFiles = XmlResourceGenerator.generate(updated)
            val smaliFiles = SmaliGenerator.generate(updated)
            val artifactErrors = ExportValidator.validateExportArtifacts(xmlFiles + smaliFiles)
            assertTrue("Export artifact validation failed: $artifactErrors", artifactErrors.isEmpty())

            val prefix = XmlResourceGenerator.sanitizePrefix(updated.exportConfig.resourcePrefix)
            val layoutXml = xmlFiles.first { it.relativePath.endsWith("layout.xml") }.content

            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}dialog_root\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}dialog_background\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}title_container\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}title_background\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}title_text\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}message_container\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}message_background\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}message_text\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}image_container\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}image_container_background\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}positive_button_container\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}positive_button_background\""))
            assertTrue(layoutXml.contains("android:id=\"@+id/${prefix}positive_button\""))
            assertTrue(layoutXml.contains("android:clipChildren=\"true\""))
            assertTrue(layoutXml.contains("android:clipToPadding=\"true\""))
            assertTrue(layoutXml.contains("android:scaleType=\"fitXY\""))
            assertTrue(layoutXml.contains("android:translationX=\"6dp\""))
            assertTrue(layoutXml.contains("android:translationY=\"-4dp\""))
            assertFalse(layoutXml.contains("androidx."))
        } finally {
            tempPng.delete()
        }
    }

    @Test
    fun `component image config preserves fitXY offset overlay and generates valid xml attributes`() {
        val tempWebp = File.createTempFile("dm_fitxy_test", ".webp").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }
        try {
            val original = ComponentImageConfig(
                enabled = true,
                imagePath = tempWebp.absolutePath,
                scaleType = ImageScaleOption.FIT_XY,
                scalePercent = 135,
                position = BgImagePosition.BOTTOM,
                offsetXdp = -12,
                offsetYdp = 18,
                alphaPercent = 72,
                cornerRadiusDp = 22f,
                overlayColor = "#FF1E293B",
                overlayOpacityPercent = 45
            )
            val base = DialogTypeRegistry.createDefaultProject(DialogType.IMAGE)
            val projectWithBg = base.copy(
                imageConfig = base.imageConfig.copy(visible = true, presetIcon = IconPreset.STUDIO, position = ImagePosition.TOP_CENTER),
                imageContainerBgImage = original
            )
            assertEquals(original, projectWithBg.imageContainerBgImage)

            val artifacts = XmlResourceGenerator.generate(projectWithBg) + SmaliGenerator.generate(projectWithBg)
            assertTrue(ExportValidator.validateExportArtifacts(artifacts).isEmpty())

            val layoutXml = artifacts.first { it.relativePath.endsWith("layout.xml") }.content
            assertTrue(layoutXml.contains("android:scaleType=\"fitXY\""))
            assertTrue(layoutXml.contains("android:scaleX=\"1.35\""))
            assertTrue(layoutXml.contains("android:translationX=\"-12dp\""))
            assertTrue(layoutXml.contains("android:translationY=\"18dp\""))
            assertTrue(layoutXml.contains("#721E293B") || layoutXml.contains("#731E293B"))
        } finally {
            tempWebp.delete()
        }
    }

    @Test
    fun `profile dialog and per-component background images export cleanly`() {
        val tempWebp = File.createTempFile("dm_test_bg", ".webp").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }
        try {
            val base = DialogTypeRegistry.createDefaultProject(DialogType.PROFILE)
            val updated = base.copy(
                profileBgImage = ComponentImageConfig(enabled = true, imagePath = tempWebp.absolutePath)
            )
            assertTrue(ExportValidator.validate(updated).isEmpty())

            val xmlFiles = XmlResourceGenerator.generate(updated)
            val smaliFiles = SmaliGenerator.generate(updated)
            assertTrue(ExportValidator.validateExportArtifacts(xmlFiles + smaliFiles).isEmpty())

            val paths = xmlFiles.map { it.relativePath }
            assertTrue(paths.any { it.endsWith("avatar_frame.xml") })
            assertTrue(paths.any { it.endsWith("profile_bg_img.webp") })
            val layoutXml = xmlFiles.first { it.relativePath.endsWith("layout.xml") }.content
            assertTrue(layoutXml.contains("profile_bg_img"))
            assertTrue(layoutXml.contains(updated.profileConfig.username))
        } finally {
            tempWebp.delete()
        }
    }

    @Test
    fun `export artifact validator catches malformed xml unresolved drawable and bad smali`() {
        val base = DialogTypeRegistry.createDefaultProject(DialogType.SIMPLE)
        val valid = XmlResourceGenerator.generate(base) + SmaliGenerator.generate(base)
        assertTrue(ExportValidator.validateExportArtifacts(valid).isEmpty())

        val badXml = valid + GeneratedArtifact(
            relativePath = "res/layout/broken_layout.xml",
            content = "<FrameLayout><TextView></FrameLayout>"
        )
        assertTrue(ExportValidator.validateExportArtifacts(badXml).any { it.contains("Malformed XML") })

        val missingDrawableRef = valid + GeneratedArtifact(
            relativePath = "res/layout/ref_layout.xml",
            content = """<?xml version="1.0" encoding="utf-8"?><FrameLayout xmlns:android="http://schemas.android.com/apk/res/android" android:background="@drawable/does_not_exist" />"""
        )
        assertTrue(ExportValidator.validateExportArtifacts(missingDrawableRef).any { it.contains("Unresolved @drawable/does_not_exist") })

        val outOfBoundsConst4 = listOf(
            GeneratedArtifact(
                relativePath = "smali/com/target/app/Bad.smali",
                content = ".class public Lcom/target/app/Bad;\n.super Ljava/lang/Object;\n.method public test()V\n    .locals 1\n    const/4 v0, 0x10\n    return-void\n.end method\n"
            )
        )
        assertTrue(SmaliValidator.validateProjectSmali(outOfBoundsConst4).any { it.contains("out of range") })
    }

    @Test
    fun `integration guide references ClickListener assets canonical IDs and user package`() {
        val base = DialogTypeRegistry.createDefaultProject(DialogType.CUSTOM)
        val custom = base.copy(
            exportConfig = base.exportConfig.copy(
                targetPackage = "com.custom.target",
                className = "MyProDialog",
                resourcePrefix = "pro_dlg_"
            )
        )
        val guide = IntegrationGuideGenerator.generate(custom)
        assertTrue(guide.contains("smali/com/custom/target/MyProDialog.smali"))
        assertTrue(guide.contains("smali/com/custom/target/ClickListener.smali"))
        assertTrue(guide.contains("Lcom/custom/target/DialogManager;->show"))
        assertTrue(guide.contains("res/layout/pro_dlg_layout.xml"))
        assertTrue(guide.contains("pro_dlg_dialog_root"))
        assertTrue(guide.contains("assets/"))
    }

    @Test
    fun `export validator catches invalid package class prefix and missing images`() {
        val base = DialogTypeRegistry.createDefaultProject(DialogType.CUSTOM)
        val badPkg = base.copy(exportConfig = base.exportConfig.copy(targetPackage = "BadPackage"))
        assertTrue(ExportValidator.validate(badPkg).any { it.contains("Invalid target package") })

        val badClass = base.copy(exportConfig = base.exportConfig.copy(className = "DialogManager"))
        assertTrue(ExportValidator.validate(badClass).any { it.contains("conflicts") })

        val clickClass = base.copy(exportConfig = base.exportConfig.copy(className = "ClickListener"))
        assertTrue(ExportValidator.validate(clickClass).any { it.contains("conflicts") })

        val missingPng = base.copy(backgroundMode = BackgroundMode.PNG_IMAGE, bgImagePath = "/does/not/exist.png")
        assertTrue(ExportValidator.validate(missingPng).any { it.contains("missing") })

        val missingTitleImg = base.copy(
            titleBgImage = ComponentImageConfig(enabled = true, imagePath = "/no/such/title_bg.jpg")
        )
        assertTrue(ExportValidator.validate(missingTitleImg).any { it.contains("Title background image") })

        val missingBtnImg = base.copy(
            positiveButton = base.positiveButton.copy(
                enabled = true,
                bgImage = ComponentImageConfig(enabled = true, imagePath = "/no/such/btn_bg.png")
            )
        )
        assertTrue(ExportValidator.validate(missingBtnImg).any { it.contains("Positive button background image") })
    }

    @Test
    fun `color utils handles argb channels hex parsing alpha and luminance accurately`() {
        val blue = ColorUtils.parseColorSafe("#0A84FF")
        assertEquals("#FF0A84FF", ColorUtils.toHexArgb(blue))
        assertEquals(255, ColorUtils.alphaOf(blue))
        assertEquals(10, ColorUtils.redOf(blue))
        assertEquals(132, ColorUtils.greenOf(blue))
        assertEquals(255, ColorUtils.blueOf(blue))
        assertTrue(ColorUtils.isLightColor(ColorUtils.parseColorSafe("#FFFFFF")))
        assertFalse(ColorUtils.isLightColor(ColorUtils.parseColorSafe("#0F172A")))
        val half = ColorUtils.withAlphaPercent(blue, 50)
        assertTrue(ColorUtils.toHexArgb(half).startsWith("#7F") || ColorUtils.toHexArgb(half).startsWith("#80"))
    }
}
