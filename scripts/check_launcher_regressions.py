#!/usr/bin/env python3
"""Source-level regression guards; not a replacement for Android runtime tests."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/java/com/hayalos/launcher"

def source(name):
    return (ROOT / name).read_text(encoding="utf-8")

class LauncherRegressionGuards(unittest.TestCase):
    def test_haybook_offline_story_licenses(self):
        import json
        catalog = ROOT.parents[3] / "assets/haybook/turkish_children.json"
        stories = json.loads(catalog.read_text(encoding="utf-8"))
        self.assertEqual(len(stories), len({story["id"] for story in stories}))
        self.assertGreaterEqual(sum(bool(story.get("text")) for story in stories), 29)
        for story in stories:
            self.assertTrue(story.get("author"), story["id"])
            self.assertIn(story.get("license"), ("CC-BY", "CC-BY-NC"), story["id"])
            if story.get("text"):
                self.assertEqual(story["license"], "CC-BY", story["id"])
                self.assertIn("Kaynak ve künye:", story["text"])
                self.assertIn(story["url"], story["text"])
                self.assertIn("Translation:", story["text"])
            else:
                self.assertEqual(story["license"], "CC-BY-NC", story["id"])

    def test_speech_component_versioned_release_asset(self):
        repo = Path(__file__).resolve().parents[1]
        gradle = (repo / "speechcomponent/build.gradle.kts").read_text(encoding="utf-8")
        release = (repo / ".github/workflows/android.yml").read_text(encoding="utf-8")
        components = source("HayalComponents.kt")
        self.assertIn("versionCode = 2", gradle)
        self.assertIn("HayalOS-Ses-Tanima-v2.apk", components)
        self.assertIn("if (this == PDF || this == SPEECH) 2L else 1L", components)
        self.assertIn("HayalOS-Ses-Tanima-v2.apk", release)
        self.assertIn("versionCode='2'", release)

    def test_release_and_android_tests_trigger_on_same_source_paths(self):
        repo = Path(__file__).resolve().parents[1]
        release = (repo / ".github/workflows/android.yml").read_text(encoding="utf-8")
        tests = (repo / ".github/workflows/android-tests.yml").read_text(encoding="utf-8")
        def push_paths(workflow):
            block = workflow.split("  push:\n", 1)[1].split("  pull_request:", 1)[0]
            return {line.strip() for line in block.splitlines() if line.strip().startswith("- ")}
        self.assertTrue(push_paths(release))
        self.assertEqual(push_paths(release), push_paths(tests))
        self.assertIn('- ".github/workflows/android-tests.yml"', push_paths(tests))
        self.assertNotIn('- "docs/**"', push_paths(tests))

    def test_retired_feed_is_absent_from_distribution(self):
        repo = Path(__file__).resolve().parents[1]
        markers = ("haylife", "hayuniverse", "hayfeed", "hay_feed", "hay-feed", "hayalos_reader", "feedreader", "feedscreen")
        roots = [*repo.glob("*/src/main"), repo / "haycast-pwa", repo / "cloudflare/haycast-relay/src"]
        for root in roots:
            for path in root.rglob("*"):
                if not path.is_file():
                    continue
                relative = path.relative_to(repo)
                name = str(relative).lower()
                if path.suffix.lower() in {".kt", ".java", ".xml", ".html", ".js", ".ts", ".webmanifest", ".json", ".pro", ".svg"}:
                    name += "\n" + path.read_text(encoding="utf-8").lower()
                for marker in markers:
                    self.assertNotIn(marker, name, f"{relative} içinde kaldırılan modül bulundu")

    def test_hayfeed_and_haylife_removed(self):
        main = source("MainActivity.kt")
        self.assertNotIn("HayUniversePage(ui", main)
        self.assertNotIn("HayFeedPage(ui", main)
        self.assertNotIn("FeedScreen(", main)
        self.assertNotIn("HayFeed", source("Pages.kt"))
        for removed in ("FeedScreen.kt", "FeedReader.kt"):
            self.assertFalse((ROOT / removed).exists())
        for file in ("TopIconAppearance.kt", "TvHome.kt"):
            self.assertNotRegex(source(file).lower(), "haylife|hayfeed|hayuniverse")
        self.assertNotRegex(main.lower(), "haylife|hayuniverse|hayfeed")
        self.assertRegex(main, r"else -> HomeLayout\(ui, theme(?:[,)]|\s)")
        self.assertNotIn("HayLifePage(ui", main)
        self.assertIn('"haybook" -> HayBookPage(', main)
        self.assertNotIn('"hayuniverse" -> HayUniversePage(ui', main)
        self.assertIn('"phone_edit", "haycast" -> HayalCenterShell', main)
        self.assertNotIn("HayStorePage", main)
        self.assertNotIn("GamesPage", main)
        self.assertFalse((ROOT / "HayStore.kt").exists())
        self.assertFalse((ROOT / "Games.kt").exists())
        self.assertFalse((ROOT / "RetroLibraryActivity.kt").exists())
        self.assertFalse((ROOT / "HayFeedPage.kt").exists())
        self.assertFalse((ROOT / "HayFeedSocialAddress.kt").exists())
        self.assertFalse((ROOT / "HayFeedSourceCatalog.kt").exists())
        self.assertFalse((ROOT.parents[2] / "res/drawable/ic_haylife.xml").exists())
        self.assertFalse((ROOT.parents[4] / "cloudflare/hayfeed-auth").exists())

    def test_hayuniverse_removed(self):
        self.assertFalse((ROOT / "HayUniversePage.kt").exists())
        self.assertFalse((ROOT / "HayUniverseRealMedia.kt").exists())
        self.assertNotIn("HayUniverseMath", source("HayBookPage.kt"))
        self.assertNotIn("onUniverse", source("HayBookPage.kt"))
        self.assertIn("bookJoystickHandler", source("MainActivity.kt"))
        self.assertIn("bookAxisDirection", source("HayBookPage.kt"))
        self.assertIn("HayBook", source("TvHome.kt"))

    def test_haybook_reader(self):
        reader = source("HayBookPage.kt")
        lib = source("HayBookLibrary.kt")
        for marker in ("PaperLeaf", "BookSpeech", "onRangeStart", "HayBookAudio", "HayBookLibrary.savePosition", "BookCover", "OpenDocument", "flip.animateTo"):
            self.assertIn(marker, reader)
        for marker in ("PdfRenderer", "ZipFile", "safeZipPath", "paginate", "gutenberg.org", "savePosition"):
            self.assertIn(marker, lib)
        self.assertIn("HayBookPage(", source("MainActivity.kt"))
        self.assertIn("moveReadingOffset", reader)
        self.assertIn("HayBookExamPage", reader)
        self.assertIn("HayBookCatalogShelf", reader)
        self.assertIn("HayBookChildren", reader)
        self.assertIn("HayBookStores", reader)
        self.assertIn("HayBookHeritage", reader)
        self.assertIn("HayBookWriter", reader)
        self.assertIn("downloadQuran", lib)
        self.assertIn("downloadElmalili", lib)
        self.assertIn("versePages", lib)
        self.assertIn("createAuthored", lib)
        self.assertIn("Kitap filtreleri", reader)
        self.assertIn("exportTransfer", lib)
        self.assertIn("importTransfer", lib)
        self.assertIn("startDriving", source("HayBookExamPage.kt"))
        self.assertIn("HayBook • Ses Stüdyosu", reader)
        self.assertIn("allowNetwork", reader)
        self.assertIn("HayExamBank", source("HayBookExamPage.kt"))
        self.assertIn("driving_last10", source("HayBookExamPage.kt"))
        self.assertIn("HayDrivingResources", source("HayBookExamPage.kt"))
        self.assertIn("downloadDrivingPdf", lib)
        self.assertIn("hayDrivingArchive", source("HayBookDrivingResources.kt"))
        self.assertIn("Sayfaya Git", reader)
        self.assertIn("readerFocus.requestFocus()", reader)
        self.assertIn("import androidx.compose.material.icons.rounded.MenuBook", source("TvHome.kt"))
        self.assertIn("HayBookLibrary.isBookUri", source("PhoneEditCenter.kt"))

    def test_haybook_tv_navigation_routing(self):
        reader = source("HayBookPage.kt")
        main = source("MainActivity.kt")
        for marker in ("NativeKey.KEYCODE_DPAD_UP->moveReadingOffset(-1)",
                       "NativeKey.KEYCODE_DPAD_DOWN->moveReadingOffset(1)",
                       "NativeKey.KEYCODE_DPAD_LEFT->turn(-1)",
                       "NativeKey.KEYCODE_DPAD_RIGHT->turn(1)",
                       "page=spreadStart(speakPage)", "page=spreadStart(next)",
                       "targetPage !in textPages.indices", "getLineStart(line)",
                       "scroll.viewportSize", "if(showLibrary&&controls)",
                       "if(openMenu){if(e.type==KeyEventType.KeyUp&&!e.nativeKeyEvent.isCanceled)controls=true}"):
            self.assertIn(marker, reader)
        local_keys = main.split('page == "haybook" && native.keyCode', 1)[1].split("false //", 1)[0]
        for key in ("KEYCODE_PAGE_UP", "KEYCODE_PAGE_DOWN", "KEYCODE_MEDIA_PLAY_PAUSE", "KEYCODE_BUTTON_L1", "KEYCODE_BUTTON_R1"):
            self.assertIn(key, local_keys)

    def test_haybook_voice_and_separate_screens(self):
        reader = source("HayBookPage.kt")
        exam = source("HayBookExamPage.kt")
        remote = source("HayTvPhoneRemote.kt")
        self.assertNotIn("Column(Modifier.weight(2.95f)", reader)
        self.assertIn("showLibrary=false;controls=false", reader)
        self.assertIn("BookShelfRow", reader)
        self.assertIn("drawerOpen", reader)
        self.assertIn("downloadTurkishStory", source("HayBookLibrary.kt"))
        self.assertIn("BookPaperSound", reader)
        voice = source("HayBookVoice.kt")
        self.assertIn("RecognizerIntent.ACTION_RECOGNIZE_SPEECH", voice)
        self.assertIn("SpeechRecognizer.createSpeechRecognizer", voice)
        for text in (reader, exam):
            self.assertIn("rememberHayVoice", text)
            self.assertIn("KEYCODE_F10", text)
        for marker in ("hayExamChoice", "engine.destroy()", "Lifecycle.State.RESUMED", "RequestPermission()"):
            self.assertIn(marker, voice)
        self.assertIn("readingQuestion||mediaPlaying", exam)
        self.assertIn("key(q.id){HayExamMedia", exam)
        for action in ("book_a", "book_next", "book_read", "book_scroll_down"):
            self.assertIn(action, remote)
            self.assertIn(action, source("MainActivity.kt"))

    def test_exam_visual_media_grouped_appearance_and_back_escape(self):
        exam = source("HayBookExamPage.kt")
        media = source("HayBookExamMedia.kt")
        resources = source("HayBookDrivingResources.kt")
        appearance = source("ThemeElementAppearance.kt")
        dock = source("Widgets.kt")
        escape = source("service/HayalRemoteAccessibilityService.kt")
        for marker in ("imageUrl", "videoUrl", "hayExamVisualQuestions"):
            self.assertIn(marker, exam)
        for marker in ("VideoView", "ContentScale.Fit", "Canlandırmayı izle", "Görseli büyüt"):
            self.assertIn(marker, media)
        self.assertIn("Eğitim videoları", resources)
        self.assertIn("appearanceGroups", appearance)
        self.assertIn("dockGroup", dock)
        self.assertIn('getBoolean("longBackHome",true)', escape)
        self.assertIn("GLOBAL_ACTION_HOME", escape)
        self.assertIn("return super.onKeyEvent(event)", escape)

    def test_strict_exam_commands_and_verified_app_stop(self):
        voice = source("HayBookVoice.kt")
        exam = source("HayBookExamPage.kt")
        ui = source("Ui.kt")
        main = source("MainActivity.kt")
        recent = source("Pages.kt")
        service = source("service/HayalRemoteAccessibilityService.kt")
        self.assertIn('text=="sik "+letter', voice)
        self.assertIn('normalizeHayVoice(raw)=="sonraki soru"', voice)
        self.assertNotIn("options.indexOfFirst", voice)
        self.assertIn("if(strictExam)choices.take(1)", voice)
        self.assertIn("strictExam=true", exam)
        self.assertIn("hayExamNext(heard)", exam)
        self.assertNotIn("focusVisibilityRequester.bringIntoView()", ui)
        self.assertIn("LaunchedEffect(page, windowFocused, overlayOpen, television)", main)
        self.assertIn("Directions always reach Compose", main)
        self.assertIn("it.pkg !in stoppedPackages.orEmpty()", recent)
        self.assertNotIn("requestForceStop(app.pkg)", recent)
        self.assertNotIn("requestForceStopBatch(closable", recent)
        self.assertIn("HayalShizukuAccess.forceStop(ctx, app.pkg)", recent)
        self.assertIn("RecentAppPolicy.batchTargets", recent)
        self.assertIn("RecentAppPolicy.canManage", recent)
        self.assertIn("openAppInfo(app.pkg)", recent)
        self.assertIn("FLAG_STOPPED", service)
        self.assertIn("targetShown&&button!=null", service)
        self.assertIn("warning!=null&&positive!=null", service)
        self.assertIn("safeCloseTarget", service)

    def test_recording_library_exports_and_poster_fallback(self):
        recorder = source("HayTvLocalTimeshift.kt")
        player = source("HayTvPlayer.kt")
        home = source("TvHome.kt")
        iptv = source("Iptv.kt")
        for marker in ("HayRecordingMeta", "saveDirect", "directExtension", "ZipOutputStream", "Sezon ", "metadata.json"):
            self.assertIn(marker, recorder)
        self.assertIn('ActivityResultContracts.CreateDocument("application/zip")', player)
        self.assertIn("canVodRecord", player)
        self.assertIn("recordSeason", player)
        self.assertIn("posterFailed", home)
        self.assertIn('val defaultShelfOrder = listOf("movies", "series", "channels", "radio",', source("TvThemeCatalog.kt"))
        self.assertIn('sections.shelfOrder().filter { sections.homeShelfVisible(it) }.forEach { shelfKey ->', home)
        self.assertIn('sections.moveShelf(key, next - from)', source("HayalSettingsCatalog.kt"))
        self.assertIn('sections.setShelfOrder(before)', source("HayalSettingsCatalog.kt"))
        for label in ("Film İzle", "Dizi İzle", "TV İzle", "Radyo Dinle"):
            self.assertIn('MosaicContentShelf("' + label + '"', home)
        self.assertNotIn("androidx.compose.runtime.androidx.compose.runtime.key", source("Pages.kt"))
        self.assertIn("open-caminandes-3", iptv)

    def test_radio_catalog_separation_recording_and_optional_sections(self):
        iptv = source("Iptv.kt")
        index = source("HayTvHomeIndex.kt")
        player = source("HayTvPlayer.kt")
        home = source("TvHome.kt")
        center = source("HayTvSourceCenter.kt")
        pages = source("Pages.kt")
        modules = source("ModuleSystem.kt")
        main = source("MainActivity.kt")
        updater = source("RemoteContentUpdates.kt")
        self.assertIn('kind = "radio", description', iptv)
        self.assertIn('db.page(kind = "radio", limit = 500, excludedSources = hidden)', iptv)
        self.assertNotIn('setOf("radio-browser","rtsp")', iptv)
        self.assertIn('key != "widgets"', source("TvThemeCatalog.kt"))
        self.assertIn('__browse_radio__', home)
        self.assertIn('category = "Tümü"', player)
        self.assertIn("oldVersion < 3", index)
        self.assertIn("manualSelectionGeneration!=generation", player)
        self.assertIn("recordWallEnd", player)
        self.assertIn("recordPlanProgram=program", player)
        self.assertIn('listOf("Hızlı","Saat","EPG")', player)
        self.assertIn('listOf("Cihaz","USB","Bulut")', player)
        self.assertIn("ActivityResultContracts.OpenDocumentTree()", player)
        self.assertIn("recordPlans.take(25)", player)
        self.assertIn("acceptedRights", center)
        self.assertIn("CC BY 3.0", iptv)
        self.assertIn("Yayın hakları ve içerik kullanımı", source("HayalInformationUi.kt"))
        self.assertIn("yayıncı lisansı yerine geçmez", source("HayalInformationUi.kt"))
        self.assertIn("HayalSections.pageEnabled", main)
        self.assertIn("HayTvPhoneRemote.stop()", modules)
        self.assertIn("tvListingsGranted,playerEnabled", home)
        self.assertIn("HayalPhysicalKeys.save", pages)
        self.assertIn("onBackPressedDispatcher.onBackPressed()", main)
        self.assertIn("KEYCODE_TV_CONTENTS_MENU", main)
        self.assertIn("focusProperties{down=firstSettingsFocus}", pages)
        self.assertIn("/main/content/", updater)

    def test_menu_back_and_dock_context_routing(self):
        main = source("MainActivity.kt")
        dock = source("Widgets.kt")
        home = source("TvHome.kt")
        ui = source("Ui.kt")
        service = source("service/HayalRemoteAccessibilityService.kt")
        self.assertIn("event.scanCode in setOf(127,139)", main)
        self.assertIn("routeLauncherMenu(event)", main)
        self.assertIn("handledMenuKeys.remove(id)", main)
        self.assertIn("handledMenuKeys[id]==event.downTime", main)
        self.assertIn("handledMenuKeys.clear();backKeysDown.clear()", main)
        self.assertIn("Triple(event.deviceId,event.keyCode,event.scanCode)", main)
        self.assertIn("LauncherMenuRoutingPolicy.normalizedMenuCode", main)
        self.assertIn('if(event.nativeKeyEvent.repeatCount==0&&!event.nativeKeyEvent.isCanceled)dispatchRemoteAction("menu")', source("HayTvPlayer.kt"))
        self.assertIn("Back is owned by Android", main)
        self.assertIn("n.eventTime-n.downTime>=550L", ui)
        self.assertIn("routeMenuFromAccessibility(event)", service)
        self.assertIn("if(backCount>=3)returnToHayalHome()", service)
        self.assertIn("externalPackage()==escapePackage", service)
        self.assertNotIn("dockItemAppearanceTarget", dock)
        self.assertNotIn("detectTapGestures(onLongPress = { showDockAppearance = true })", dock)
        self.assertNotIn("detectTapGestures(onLongPress = { showDockContainerAppearance = true })", home)
        self.assertIn("onLongClick = { ui.sheet(app) }", dock)
        self.assertIn("DockAllAppsButton(onLongClick = { showDockAppearance = true },compact=referenceCompact)", dock)

    def test_launcher_remote_focus_recovery(self):
        ui = source("Ui.kt")
        main = source("MainActivity.kt")
        advanced = source("Advanced.kt")
        book = source("HayBookPage.kt")
        for marker in ("if (!actualFocus) false", "tween(if(television) 0 else focusMotionDuration)", "!n.isCanceled"):
            self.assertIn(marker, ui)
        for marker in ("pageHasFocus", "FocusDirection.Next", "isRemoteConfirmKey(native.keyCode)", "windowFocused", "overlayOpen"):
            self.assertIn(marker, main)
        self.assertIn('if (isRemoteConfirmKey(key)) listOf("long")', advanced)
        self.assertIn("!isRemoteConfirmKey(it.first)", advanced)
        self.assertIn('horizontalScroll(rememberHayalScrollState("haybook_row_$rowKey")).focusGroup()', book)

    def test_joined_category_ribbons_and_actual_focus(self):
        home = source("TvHome.kt")
        ui = source("Ui.kt")
        for marker in ("rememberTextMeasurer()", "measuredWidth", "scaleOnFocus = false", "Arrangement.spacedBy(0.dp)"):
            self.assertIn(marker, home)
        self.assertNotIn('HayalTopNavItem("ANA", Icons.Rounded.Home, selected = true', home)
        self.assertIn("actualFocus &&", ui)
        self.assertIn("LocalWindowInfo.current.isWindowFocused", ui)
        self.assertIn("content(focused)", ui)

    def test_tv_library_dock_and_recent_apps_layout(self):
        home = source("TvHome.kt")
        dock = source("Widgets.kt")
        main = source("MainActivity.kt")
        recent = source("Pages.kt")
        book = source("HayBookPage.kt")
        shelves = source("HayBookReferenceShelves.kt")
        self.assertIn('top = 7.dp, bottom = 7.dp', home)
        self.assertIn('if(item.kind=="live")', home)
        self.assertIn('Triple("recent","AÇIKLAR"', home)
        self.assertIn("dockIconSize", dock)
        self.assertIn("iconBudget", dock)
        self.assertIn("override fun dispatchKeyEvent(event: android.view.KeyEvent)", main)
        self.assertIn("KEYCODE_MEDIA_TOP_MENU", main)
        self.assertIn("launcherMenuHandler", main)
        self.assertIn("LazyVerticalGrid(GridCells.Fixed(columns)", recent)
        self.assertIn("ACTION_APPLICATION_DETAILS_SETTINGS", recent)
        self.assertIn("ACTION_OPEN_RECENTS", recent)
        self.assertIn("ACTION_USAGE_ACCESS_SETTINGS", recent)
        self.assertIn("shelfViewport*.39f", book)
        self.assertIn("homeFocus(LocalTheme.current)", shelves)
        self.assertIn("ContentScale.Fit", shelves)

    def test_recording_controls_and_delete_focus(self):
        player = source("HayTvPlayer.kt")
        dvr = source("HayTvLocalTimeshift.kt")
        for marker in ("recordPlanDialog", "recordScheduledAt", "recordingPaused", "recordOverlayFocus", "recordDeleteFocus", "toggleRecordingPause()", "finishRecording()", 'HayPlayerKey(Icons.Rounded.Delete,"Sil"'):
            self.assertIn(marker, player)
        self.assertIn("if(removed)", player)
        self.assertIn("recordingControl?.paused == true", dvr)
        self.assertIn("recordingControl?.stopRequested", dvr)
        self.assertIn("observedSequence", dvr)

    def test_haybook_pdf_text_and_ocr(self):
        extract = source("HayBookTextExtraction.kt")
        reader = source("HayBookPage.kt")
        service = Path(__file__).resolve().parents[1] / "ocrcomponent/src/main/java/com/hayalos/components/ocr/OcrService.kt"
        self.assertIn("TextRecognizerOptions.DEFAULT_OPTIONS", service.read_text())
        pdf_service = Path(__file__).resolve().parents[1] / "pdfcomponent/src/main/java/com/hayalos/components/pdf/PdfTextService.kt"
        self.assertIn("PDFTextStripper", pdf_service.read_text())
        self.assertNotIn("PDDocument.load", extract)
        for marker in ("HayalComponent.PDF", "HayalBinding.pdfText(ctx)", "HayalBinding.ocr(ctx)", "client.api.readPage", "bitmap.recycle()", "saveExtracted"):
            self.assertIn(marker, extract)
        self.assertIn("extractReadableBook()", reader)
        self.assertIn("HayBookTextExtraction.createReadableCopy", reader)
        self.assertIn("fun saveExtracted", source("HayBookLibrary.kt"))

    def test_haybook_translation_range_and_compact_headers(self):
        book = source("HayBookPage.kt")
        translation = source("HayBookTranslation.kt")
        lib = source("HayBookLibrary.kt")
        pages = source("Pages.kt")
        for marker in ("openTurkishVersion()", "turkishEdition", "translateFirst", "translateLast", "prepareTranslationModels", "ACTION_INSTALL_TTS_DATA", "if(wide)14.dp else 10.dp"):
            self.assertIn(marker, book)
        self.assertIn("content.pages.subList(first,last+1)", translation)
        self.assertIn("prepareLanguages", translation)
        self.assertIn("turkishCatalogEdition", lib)
        self.assertIn("Modifier.width(if(compact)120.dp else 200.dp)", pages)
        self.assertIn("Modifier.width(146.dp).height(40.dp)", pages)

    def test_detail_trailer_actor_fallback_and_keyboard_gate(self):
        detail = source("HayalMediaDetailDialog.kt")
        metadata = source("HayalMediaDetailMetadata.kt")
        iptv = source("Iptv.kt")
        widgets = source("Widgets.kt")
        pages = source("Pages.kt")
        main = source("MainActivity.kt")
        self.assertIn('embeddedTrailer=true', detail)
        self.assertIn('trailerFullscreen', detail)
        self.assertIn('startSecond=initialSecond', detail)
        self.assertNotIn('DetailButton("Duraklat"', detail)
        self.assertNotIn('DetailButton("Devam et"', detail)
        self.assertIn('.origin(HayalTrailerSupport.referrerOrigin(viewContext.packageName))', iptv)
        self.assertIn("FOCUS_BLOCK_DESCENDANTS", iptv)
        self.assertIn("haswbstatement:P345=", metadata)
        self.assertIn('claims(actor,"P18")', metadata)
        self.assertIn("watchhub.strem.io/stream/", metadata)
        self.assertIn("regionVerified", detail)
        self.assertIn("HayalGatedTextField", widgets)
        self.assertIn("readOnly=readOnly||!editing", widgets)
        self.assertIn("hayal_settings_shortcut_", pages)
        self.assertIn("initialAppearance=true", main)

    def test_detail_source_discovery_and_embedded_video(self):
        detail = source("HayalMediaDetailDialog.kt")
        metadata = source("HayalMediaDetailMetadata.kt")
        discovery = source("HayalDetailDiscovery.kt")
        index = source("HayTvHomeIndex.kt")
        player = source("HayTvPlayer.kt")
        home = source("TvHome.kt")
        for marker in ("matchDetails", "refreshCatalogsIfStale", "turkishSynopsis", "probeTracks", "YouTubeStreamSurface", "playYouTube", "trailerLanguage"):
            self.assertIn(marker, detail)
        self.assertIn('YouTubeStreamSurface', detail)
        self.assertIn("DailymotionEmbedSurface", detail)
        self.assertIn("HayalTrailerSupport.openLabelFor", detail)
        support = source("HayalTrailerSupport.kt")
        self.assertIn("YouTube'da aç", support)
        self.assertIn("Dailymotion'da aç", support)
        self.assertIn('kind=? AND source_id<>?', index)
        self.assertIn("query.wikidata.org", metadata)
        self.assertIn("tr.wikipedia.org", metadata)
        self.assertIn("include_video_language=tr,en,null", metadata)
        self.assertIn("/watch/providers", metadata)
        self.assertIn("videoEmbeddable", discovery)
        self.assertIn("channelId !in channels", discovery)
        self.assertIn("player.release()", discovery)
        self.assertIn("consumePlayback()", player)
        self.assertIn("extractYouTubeVideoId(effectiveStreamUrl)", player)
        self.assertIn('item.sourceName=="YouTube"', home)

    def test_professional_media_detail_dialog(self):
        home = source("TvHome.kt")
        detail = source("HayalMediaDetailDialog.kt")
        metadata = source("HayalMediaDetailMetadata.kt")
        iptv = source("Iptv.kt")
        player = source("HayTvPlayer.kt")
        self.assertIn("HayalMediaDetailDialog(media,onDismiss=", home)
        self.assertIn("aspectRatio(2f/3f)", detail)
        self.assertIn("ContentScale.Fit", detail)
        self.assertIn("detailSourceKey", detail)
        self.assertIn("chosen.sourceItemId.ifBlank{chosen.id}", detail)
        self.assertIn("Yayın akışı (EPG)", detail)
        self.assertIn("current?.description", detail)
        self.assertIn("detailRecordRequest", player)
        self.assertIn("val description: String", iptv)
        self.assertIn("v3-cinemeta.strem.io/meta/", metadata)
        self.assertIn("api.tvmaze.com/lookup/shows?imdb=", metadata)
        self.assertIn("external_source=imdb_id", metadata)
        self.assertIn("compatibleYear", metadata)
        self.assertIn("sources.forEach", detail)

    def test_haybook_full_downloads_and_translation(self):
        import collections
        import json
        reader = source("HayBookPage.kt")
        lib = source("HayBookLibrary.kt")
        catalog = source("HayBookCatalogShelf.kt")
        translation = source("HayBookTranslation.kt")
        self.assertNotIn("HayBookLibrary.installBundled(ctx)", reader)
        self.assertIn("HayBookLibrary.download(ctx,", reader)
        self.assertIn("downloadEdition(c,b)", lib)
        self.assertIn('digest == edition.getString("sha256")', lib)
        self.assertNotIn("HayBookLibrary.ensureSample(ctx)", reader)
        self.assertNotIn("HayBookLibrary.ensureStarterStories(ctx)", reader)
        self.assertIn("ActivityResultContracts.OpenMultipleDocuments()", reader)
        self.assertIn("HayBookLibrary.importUrl(ctx", reader)
        self.assertIn("İNDİRMEYİ DENE", catalog)
        self.assertIn("Diğer kayıtlar indirme adayıdır", catalog)
        self.assertIn("HayBookDiscovery.wikiSearch", catalog)
        self.assertIn('service.api.translate(source, "tr", page)', translation)
        self.assertIn('service.api.prepare(code, "tr", true)', translation)
        self.assertIn("selected.forEachIndexed", translation)
        self.assertIn("HayBookLibrary.saveTranslation", translation)
        self.assertIn("SHA-256", lib)
        self.assertIn("Eksik EPUB bölümü", lib)
        from pathlib import Path
        plan_path = Path(__file__).resolve().parents[1] / "app/src/main/assets/haybook/starter_plan.json"
        plan = json.loads(plan_path.read_text(encoding="utf-8"))
        counts = collections.Counter(row["category"] for row in plan)
        self.assertGreaterEqual(len(plan), 60)
        self.assertTrue(all(counts[key] >= 5 for key in counts))
        self.assertTrue(all(row["minChars"] >= 3000 for row in plan))

    def test_haybook_reference_library_layout(self):
        reader = source("HayBookPage.kt")
        shelves = source("HayBookReferenceShelves.kt")
        expected = ("Okumaya Devam Et", "En Çok Okunan", "Favori Kitaplar",
                    "Çocuk ve Masal", "Dinî ve Tarihî Eserler")
        offsets = [reader.index('ReferenceLibraryShelf("' + title + '"') for title in expected]
        self.assertEqual(offsets, sorted(offsets))
        for feature in ("ShelfWood", "ShelfDecorImage", "rotationY", "rotationZ",
                        "horizontalScroll", "ReferenceBook", "focusRequester"):
            self.assertIn(feature, shelves)
        self.assertIn("referenceFirst", reader)
        self.assertIn("downloadSacred(false)", reader)
        self.assertIn("downloadSacred(true)", reader)
        self.assertIn("Sana Önerilenler", reader)
        self.assertIn("val favBooks=fav.take(6)", reader)
        self.assertIn("val hero=history.take(3)", reader)
        self.assertIn("val popularBooks=popular.take(7)", reader)

    def test_haycast_discovery_does_not_bypass_pairing(self):
        discovery = source("HayCastDiscovery.kt")
        remote = source("HayTvPhoneRemote.kt")
        self.assertIn('"_haycast._tcp."', discovery)
        self.assertNotIn('setAttribute("token"', discovery)
        self.assertNotIn('setAttribute("pin"', discovery)
        self.assertIn("HayCastDiscovery.stopAdvertising()", remote)
        self.assertIn("pinFailures>=8", remote)
        self.assertIn("MessageDigest.isEqual", remote)
        self.assertNotIn("context?.applicationContext?.let { enableRelay(it) }", remote)
        self.assertIn("HayCastDiscovery.stopScan()", source("PhoneEditCenter.kt"))

    def test_home_layout_backup(self):
        backup = source("Backup.kt")
        for name in ("hayalos_unified_home", "hayalos_top_nav_buttons", "hayalos_top_menu_buttons"):
            self.assertIn('"' + name + '"', backup)

    def test_dock_scale(self):
        home = source("TvHome.kt")
        self.assertIn("width(verticalDockWidth)", home)
        self.assertIn("horizontalDockWidth", home)
        self.assertNotIn("coerceIn(.60f, .86f)", home)
        widgets = source("Widgets.kt")
        self.assertNotIn("DockSettingsButton", widgets)
        self.assertIn("if (t.isSignatureTheme()) 1f else dockPrefs.getFloat", widgets)
        self.assertIn("fullDockTileWidth", widgets)
        self.assertIn("if (theme.isSignatureTheme()) Modifier.fillMaxWidth()", home)

    def test_player_modal_timer(self):
        player = source("HayTvPlayer.kt")
        modal = player.split("val playerModalOpen =", 1)[1].split("val playerPanelOpen =", 1)[0]
        for state in ("pinDialog", "pinSetupDialog", "infoDialog", "historyDialog", "backupDialog", "captionDialog", "trackDialogType", "remoteResetConfirm", "receivedDeleteCandidate", "sourceCenterVisible", "settingsDialog", "recordingsDialog"):
            self.assertIn(state, modal)
        self.assertIn("val playerPanelOpen = toolsDrawer || libraryDialog || epgDialog || playerModalOpen || adaptiveTray", player)
        self.assertIn("HayPlayerControlPolicy.canAutoHide(",player)
        policy=source("HayPlayerControlPolicy.kt")
        self.assertIn("hasPlayable && isPlaying && !browsing && !panelOpen && timeoutSeconds > 0",policy)

    def test_player_single_entry_and_focus_routing(self):
        player = source("HayTvPlayer.kt")
        helper = source("HayTvRemoteNavigation.kt")
        # One primary EPG control per placement, not one literal for every layout:
        # legacy/compact top, Nova bottom, Mosaic right, Ivory bottom.
        self.assertEqual(player.count('HayPlayerKey(Icons.Rounded.CalendarMonth, "EPG"'), 3)
        self.assertIn('if (mediaMode == "live" && !approvedWide && !contextWide) HayPlayerKey(Icons.Rounded.CalendarMonth, "EPG"', player)
        self.assertIn('if (novaPanel && mediaMode == "live") nowNextStrip(true)', player)
        self.assertIn('if (mosaicPanel && mediaMode == "live") nowNextStrip(false)', player)
        self.assertIn('if (nova) HayPlayerKey(Icons.Rounded.CalendarMonth, "EPG"', player)
        self.assertIn('focusIdentity = "mosaic_epg") { epgDialog = true }', player)
        self.assertIn('focusIdentity = "ivory_bottom_epg") { epgDialog = true }', player)
        self.assertIn('if (mediaMode == "live" && !novaPanel && !mosaicPanel)', player)
        self.assertIn('else if (!ivoryPanel) {', player)
        self.assertNotIn('PlayerBottomIcon(Icons.Rounded.EventNote, "EPG rehberi"', player)
        self.assertNotIn("quickMenuDialog", player)
        self.assertNotIn("TrackSelectionDialogBuilder", player)
        self.assertIn("HayTvRemoteDialogWindows.send(keyCode)", player)
        self.assertIn("dispatchPhoneRemoteKey(context, android.view.KeyEvent.KEYCODE_DPAD_CENTER)", player)
        self.assertIn("LaunchedEffect(maximizedSlot, slotCount)", player)
        self.assertNotIn("LaunchedEffect(focusedSlot, maximizedSlot, slotCount)", player)
        self.assertIn("HayTvDropdownMenu(", player)
        self.assertIn("hasWindowFocus()", helper)
        self.assertIn("unregisterPopup(root)", helper)
        self.assertIn("fun canAssign(code: Int)", helper)

    def test_no_fresh_catalog_count_eviction(self):
        self.assertNotIn("?.drop(12)?.forEach { it.delete() }", source("Iptv.kt"))

    def test_pending_player_commands_are_queued(self):
        main = source("MainActivity.kt")
        self.assertIn("pendingHayCastActions.firstOrNull()", main)
        self.assertIn("pendingHayCastActions.drop(1)", main)
        self.assertNotIn("var pendingHayCastAction by", main)

    def test_signature_full_bleed_backdrops(self):
        scene = source("SignatureBackdrop.kt")
        for name in ("nature", "islamic", "space", "aurora-glass", "obsidian-cinema", "solar-luxe", "nova-command", "mosaic-pro", "ivory-lounge"):
            self.assertIn('"skin-' + name + '"', scene)
        self.assertIn("SignatureSceneBackdrop(theme, modifier)", source("TvThemeCatalog.kt"))
        self.assertIn("540.dp * (maxWidth / maxHeight)", source("TvHome.kt"))
        self.assertIn("WindowInsetsCompat.Type.systemBars()", source("MainActivity.kt"))

    def test_home_catalog_and_real_watch_history(self):
        home = source("TvHome.kt")
        self.assertIn("HayTvWatchHistory.read(context)", home)
        self.assertIn("it.watchNext && MediaCardFeedPreferences.includes", home)
        self.assertNotIn("quickEntries.getOrNull(cellIndex)", home)
        self.assertIn("homePreview=true", source("Iptv.kt"))
        self.assertIn("HayTvWatchHistory.record", source("HayTvPlayer.kt"))
        self.assertIn("resumeEpisodeId", source("HayTvPlayer.kt"))

    def test_signature_skin_catalog(self):
        themes = source("Themes.kt")
        self.assertEqual(themes.count('    signatureSkin("skin-'), 19)
        for name in ("aurora-glass", "obsidian-cinema", "solar-luxe", "nova-command", "mosaic-pro", "ivory-lounge", "aurora-tv", "gold-vista", "web-aurora-experience", "web-signature-studio"):
            self.assertIn('signatureSkin("skin-' + name + '"', themes)
        self.assertIn('val Themes = listOf(mainSignatureTheme) + SignatureSkins.values.map', themes)
        self.assertIn('mainSignatureTheme.copy(', themes)
        self.assertIn('signatureLayoutId(themeId)', source("TvThemeCatalog.kt"))
        self.assertIn('signatureSkinCatalogV1', source("Model.kt"))
        home = source("TvHome.kt")
        self.assertIn("rotationZ=-90f", home)
        self.assertIn('val continueColumns = if (homeTheme.isSignatureTheme() && continueCount in 2..4) when(homeTheme.id)', home)
        self.assertIn('"skin-aurora-glass" -> continueCount; "skin-obsidian-cinema" -> 2; "skin-solar-luxe" -> 3.coerceAtMost(continueCount); else -> 2', home)
        self.assertIn('if(homeTheme.id == "skin-solar-luxe") { continueContent(); heroContent() }', home)
        self.assertIn('"skin-obsidian-cinema" -> if(compact) 166.dp else 260.dp', home)

    def test_premium_visual_routes(self):
        player = source("HayTvPlayer.kt")
        policy = source("HayTvApprovedPlayerPolicy.kt")
        self.assertIn('HayTvApprovedPlayerPolicy.preferenceKey(themeId)', player)
        self.assertIn('HayTvApprovedPlayerPolicy.preferenceKey(playerThemeId)', player)
        self.assertIn('HayTvApprovedPlayerPolicy.resolve(themeId, visualStyle)', player)
        self.assertIn('player_visual_style', policy)
        for theme_id in ("skin-nova-command", "skin-mosaic-pro", "skin-ivory-lounge"):
            self.assertIn(theme_id, policy)
        for tag in ("hayplayer_nova_channels", "hayplayer_nova_epg", "hayplayer_mosaic_actions",
                    "hayplayer_mosaic_carousel", "hayplayer_ivory_channels", "hayplayer_ivory_epg",
                    "hayplayer_ivory_top_controls"):
            self.assertIn(tag, player)
        self.assertIn('val frameActive = frameLayout != null && controlsVisible', player)
        self.assertIn('surfaceModifier = videoViewport', player)
        self.assertIn('modifier = videoViewport.focusProperties', player)
        self.assertIn('if (frameActive) Modifier.fillMaxSize().padding(', player)
        self.assertIn('LocalPlayerCinema provides premium', player)
        self.assertIn('PremiumPlayerRibbon(', player)
        catalog = source("HayalSettingsCatalog.kt")
        self.assertIn("val policy = HayTvApprovedPlayerPolicy", catalog)
        self.assertIn("val visualKey = policy.preferenceKey(themeId)", catalog)
        self.assertIn("p.edit().putString(visualKey", catalog)
        self.assertIn('showDetailPanel=wide&&maxWidth>=850.dp', source("HayBookPage.kt"))
        self.assertIn('HayCastConnectionHero(', source("PhoneEditCenter.kt"))
        self.assertIn('premiumControlShape', source("Widgets.kt"))
        self.assertIn('settingsRowIcon(r.title)', source("Pages.kt"))
        self.assertIn('libraryReturnFocus', source("HayBookPage.kt"))
        self.assertIn('requestBookFocus(selectedShelfFocus,libraryReturnFocus', source("HayBookPage.kt"))
        self.assertIn('pairingPanel(Modifier.fillMaxWidth())', source("PhoneEditCenter.kt"))
        self.assertIn('restoreDeviceFocus=true', source("PhoneEditCenter.kt"))
        self.assertIn('keyBringIntoView.bringIntoView()', player)
        self.assertIn('"mini_player" -> enterMiniPlayer()', player)
        self.assertIn('"pip" -> enterMiniPlayer()', player)
        self.assertIn('controlsVisible = previousControls', player)
        self.assertIn('focusIdentity = "cinema_category_$key"', player)
        self.assertIn('category = target; browseChannelIndex = 0; browseFocusSignal++', player)
        self.assertIn('onBrowse = { browseChannelIndex = selectedChannelPosition; adaptiveTray = "channels"; browseFocusSignal++ }', player)
        self.assertIn('LaunchedEffect(browseFocusSignal, channelRailSection, visibleChannels.isEmpty())', player)

    def test_ready_stream_failure_exam_alignment_and_pending_apk(self):
        policy = source("HayTvReadyStreamPolicy.kt")
        self.assertIn("FAILURE_TTL_MS", policy)
        self.assertIn("ranked.filterNot { it == failed } + ranked.filter { it == failed }", policy)
        player = source("HayTvPlayer.kt")
        self.assertIn("HayTvReadyStreamPolicy.failureRecord(providerPlaybackUrl", player)
        self.assertIn("now - lastPositionChange >= 25_000L", player)
        exam = source("HayBookExamPage.kt")
        self.assertIn("sessionIds.map{byId.getValue(it)}", exam)
        self.assertIn("!sessionComplete||questions.isEmpty()", exam)
        update = source("UpdateCenter.kt")
        self.assertIn('prefs.getString("pending_install_tag", null) == release.tag', update)
        self.assertIn("launchPendingInstall(context, release)", update)
        engine = source("HayalUpdaterEngine.kt")
        self.assertIn("pendingTag != expectedRelease.tag", engine)
        self.assertIn("HayalUpdateManager.sha256(apk).equals(expectedRelease.sha256", engine)

    def test_trailer_progress_and_drive_confirmed_offsets(self):
        detail = source("HayalMediaDetailDialog.kt")
        self.assertIn("HayalTrailerSupport.hasPlaybackStalled", detail)
        self.assertIn("android.os.SystemClock.elapsedRealtime()", detail)
        self.assertIn("Başka fragman ara", detail)
        self.assertIn("if (!discoveryLoading) discoveryRevision++", detail)
        drive = source("HayTvDriveRecording.kt")
        self.assertIn("offset = next", drive)
        self.assertIn("onProgress(offset)", drive)
        self.assertIn("verifyComplete(progress, total, md5)", drive)
        self.assertIn("onProgress(total)", drive)
        self.assertIn("readSavedSession(ctx, sKey)", drive)
        self.assertIn("saveSession(ctx, sKey, created)", drive)
        self.assertIn("clearSession(ctx, sKey)", drive)
        self.assertIn(".coerceIn(0,99)", drive)

    def test_professional_theme_and_single_player_rail(self):
        player = source("HayTvPlayer.kt")
        self.assertIn("val channelRailVertical: @Composable (Modifier) -> Unit", player)
        self.assertIn("channelRailVertical(Modifier.weight(1f).fillMaxWidth())", player)
        self.assertIn("if (!cinemaLayout && !playerControlsLocked && visibleChannels.isNotEmpty())", player)
        self.assertIn('maxHeight >= 500.dp && adaptiveTray == "none"', player)
        self.assertIn("Expanded chooser replaces either rail", player)
        self.assertIn("Tüm yayın akışı", player)
        self.assertIn("currentProgram?.let { program ->", player)
        self.assertIn("nextProgram?.let { program ->", player)
        self.assertIn("hayPlayerPanelBrush()", player)
        self.assertIn("Color(0xFFE7C58E)", player)
        self.assertIn("hayPlayerKeyBrush", player)
        self.assertIn("channelRail(true)", player)
        self.assertIn("channelRail(false)", player)
        self.assertIn("hayPlayerGlassBrush()", player)
        self.assertIn("val infoCardHeight", player)
        self.assertIn("val infoCardWidth", player)
        self.assertIn("actions.chunked(3)", player)
        self.assertIn("adaptiveSettingsSection", player)
        self.assertIn("HayPlayerKey(", player)
        self.assertIn('if (adaptiveTray == "none")', player)
        self.assertIn('adaptiveTray = "channels"', player)
        self.assertIn("adjustVolume(-.05f)", player)
        self.assertIn("adjustVolume(.05f)", player)
        self.assertIn('listOf("Görüntü", "Yayın", "Kütüphane", "Sistem")', player)
        self.assertNotIn("PlayerBottomControls(", player)
        for name in ("TvHome.kt", "PhoneEditCenter.kt", "Pages.kt", "Ui.kt"):
            self.assertIn("hayalSurfaceBrush", source(name))

    def test_premium_setup_and_brand(self):
        setup = source("HayalSetup.kt")
        for chapter in ("Hoş geldiniz", "İsteğe bağlı izinler", "Bildirim izni", "Launcher ayarı", "Tamamlandı"):
            self.assertIn(chapter, setup)
        for marker in ("setup_step_v4", "ON_RESUME", "POST_NOTIFICATIONS", "ACTION_NOTIFICATION_LISTENER_SETTINGS", "requestHayalOsHomeRole", "evaluateSystemPermissions"):
            self.assertIn(marker, setup)
        self.assertIn("FireTvHomeRedirectService", source("SystemAccessHelper.kt"))
        self.assertIn("R.drawable.ic_hayalos", setup)
        self.assertIn("HayalBrandMark", source("TvHome.kt"))

    def test_setup_permission_cards_and_component_cache(self):
        setup = source("HayalSetup.kt")
        for marker in ("SetupSection(", "Gizlilik ve güvenlik", "Modifier.fillMaxWidth(), primary = !granted", "HayalSetupMascot(", "shouldReduceSetupMotion", "remoteComponents", "queueJob?.cancel()"):
            self.assertIn(marker, setup)
        self.assertEqual(setup.count("    SetupChapter("), 10)
        components = source("HayalComponents.kt")
        self.assertIn("verifyComponentArchive(context, component, file, digest, expectedSha256)", components)
        self.assertIn("verifyComponentArchive(context, component, partial, digest, expectedSha256)", components)
        self.assertLess(components.index("if (code == 206 && !resuming)"), components.index("check(code == 200 || resuming)"))
        self.assertIn("components/${component.asset}", source("HayalComponentMetadata.kt"))

    def test_player_audio_focus_preserves_user_volume(self):
        player = source("HayTvPlayer.kt")
        self.assertIn("if (muted) 0f else (volume * audioFocusGain).coerceIn(0f, 1f)", player)
        self.assertIn("fun requestPlayerFocus(player: ExoPlayer, notifyOnDeny: Boolean = true): Boolean", player)
        self.assertIn("if (!granted)", player)
        self.assertIn("if (muted || effective <= 0f) yt.mute() else yt.unMute()", player)
        self.assertIn("yt.setVolume((effective * 100f).toInt().coerceIn(0, 100))", player)
        # One shared focus request, used by initial playback and recovery.
        self.assertEqual(1, player.count("onDuck = { gain -> updateAudioFocusGain(player, gain) }"))
        self.assertEqual(1, player.count("onPause = { pauseForAudioFocus(player) }"))
        self.assertIn("val focusGranted = shouldPlay && (HayalAudioFocusCoordinator.currentOwner()", player)
        self.assertIn("player.playWhenReady = focusGranted", player)
        self.assertIn("player.playWhenReady = false\n        player.setMediaItem(mediaItem)", player)
        recovery = player.split("fun recoverPlayback()", 1)[1].split("LaunchedEffect(playbackStatsDialog", 1)[0]
        self.assertIn("|| requestPlayerFocus(player)", recovery)
        self.assertGreaterEqual(player.count("requestPlayerFocus(player"), 5)
        self.assertNotIn("player.volume = gain", player)
        self.assertIn("runCatching { youtubePlayer?.pause() }", player)

    def test_epg_recording_selection_is_channel_scoped(self):
        player = source("HayTvPlayer.kt")
        self.assertIn("recordPlanProgram?.takeIf{it in guide.channelPrograms&&it.endMillis>now}", player)
        self.assertIn('recordPlanDialog=false;recordPlanError="";scheduleRights=false;recordPlanProgram=null', player)
        self.assertIn('LaunchedEffect(entryPlaybackKey) {\n        if(recordPlanDialog){recordPlanDialog=false;recordPlanError=""}\n        recordTargetMode="Cihaz";recordTargetUri="";recordTargetError=""\n        scheduleRights=false\n        recordPlanProgram=null', player)

    def test_persistent_hls_recording_plan(self):
        player = source("HayTvPlayer.kt")
        worker = source("HayTvScheduledRecording.kt")
        manifest = (ROOT.parents[3] / "AndroidManifest.xml").read_text(encoding="utf-8")
        for marker in ("HayTvScheduledRecording.schedule(", "HayTvScheduledRecording.cancel(", "scheduleRights", "backgroundRecordPlan"):
            self.assertIn(marker, player)
        for marker in ("OneTimeWorkRequestBuilder", "enqueueUniqueWork", "NetworkType.CONNECTED", "locked_channels", "setForeground(", "FOREGROUND_SERVICE_TYPE_DATA_SYNC", "maxBytes=2L*1024*1024*1024", "HayTvScheduledRecording.finish"):
            self.assertIn(marker, worker)
        self.assertIn("android.permission.FOREGROUND_SERVICE_DATA_SYNC", manifest)
        self.assertIn("androidx.work.impl.foreground.SystemForegroundService", manifest)

    def test_release_ui_open_detail_matches_current_header_and_prefers_clickable(self):
        import sys
        from xml.etree import ElementTree
        scripts_dir = str(Path(__file__).resolve().parent)
        if scripts_dir not in sys.path:
            sys.path.insert(0, scripts_dir)
        import release_ui as ui

        detail_src = source("HayalMediaDetailDialog.kt")
        self.assertIn('text = "HayalOS  •  " + if (live) "Canlı TV" else if (isSeries) "Dizi" else "Film"', detail_src)
        self.assertIn("wait(*headers)", (Path(scripts_dir) / "release_ui.py").read_text(encoding="utf-8"))

        home_tree = ElementTree.fromstring(
            '<hierarchy><node package="com.hayalos.launcher" enabled="true" text="FİLM" bounds="[0,0][100,40]"/>'
            '<node package="com.hayalos.launcher" enabled="true" text="DİZİ" bounds="[120,0][220,40]"/></hierarchy>'
        )
        self.assertIsNone(ui.locate(home_tree, ui.detail_headers("movie", "FİLM")))
        self.assertIsNone(ui.locate(home_tree, ui.detail_headers("series", "DİZİ")))

        detail_tree = ElementTree.fromstring(
            '<hierarchy>'
            '<node package="com.hayalos.launcher" enabled="true" text="HayalOS  •  Film" bounds="[10,10][260,50]"/>'
            '<node package="com.hayalos.launcher" enabled="true" clickable="false" text="Fragman" bounds="[10,60][110,90]"/>'
            '<node package="com.hayalos.launcher" enabled="true" clickable="true" bounds="[10,120][180,170]">'
            '<node package="com.hayalos.launcher" enabled="true" clickable="false" text="Fragman" bounds="[20,130][170,160]"/>'
            '</node>'
            '<node package="com.hayalos.launcher" enabled="true" clickable="true" bounds="[200,120][360,220]">'
            '<node package="com.hayalos.launcher" enabled="true" clickable="false" content-desc="Fragmanı oynat" bounds="[250,150][310,200]"/>'
            '</node>'
            '</hierarchy>'
        )
        self.assertEqual(ui.locate(detail_tree, ui.detail_headers("movie", "FİLM")), (135, 30))
        self.assertEqual(ui.locate(detail_tree, ("Fragman",), prefer_clickable=True), (95, 145))
        self.assertEqual(ui.locate(detail_tree, ("Fragmanı oynat", "Fragman"), prefer_clickable=True), (280, 175))

        series_tree = ElementTree.fromstring(
            '<hierarchy><node package="com.hayalos.launcher" enabled="true" text="HayalOS  •  Dizi" bounds="[10,10][260,50]"/></hierarchy>'
        )
        self.assertEqual(ui.locate(series_tree, ui.detail_headers("series", "DİZİ")), (135, 30))

    def test_postmessage_origin_and_source_validation(self):
        preview = source("SilentMediaPreview.kt")
        self.assertIn("trustedOrigin=!!orig&&(orig===String(window.location.origin||'').toLowerCase()||/^https:\\/\\/([a-z0-9-]+\\.)?dailymotion\\.com$/.test(orig))", preview)
        self.assertIn("var trustedSource=!e.source||e.source===window||e.source===window.parent;", preview)
        self.assertIn("if(!trustedOrigin||!trustedSource)return;", preview)
        self.assertIn("private fun dmTargetExpr()", preview)
        dm_lines = [line for line in preview.splitlines() if "postMessage(" in line]
        self.assertGreaterEqual(len(dm_lines), 6)
        for line in dm_lines:
            self.assertIn(",${dmTargetExpr()})", line)
        self.assertNotRegex(preview, r"postMessage\([^\n]+,\s*['\"]\*['\"]\)")

        repo = Path(__file__).resolve().parents[1]
        for sw_path in (repo / "haycast-pwa/sw.js", repo / "app/src/main/assets/haycast/sw.js"):
            sw = sw_path.read_text(encoding="utf-8")
            self.assertIn("if (event.origin && event.origin !== self.location.origin) return;", sw)

if __name__ == "__main__":
    unittest.main()
