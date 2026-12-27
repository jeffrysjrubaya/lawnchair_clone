package app.lawnchair.icons.iconpack

import android.content.ComponentName
import android.content.Context
import android.content.res.Resources
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat
import app.lawnchair.icons.ClockMetadata
import app.lawnchair.icons.ExtendedBitmapDrawable
import app.lawnchair.icons.picker.IconEntry
import app.lawnchair.icons.picker.IconPickerCategory
import app.lawnchair.icons.picker.IconPickerItem
import app.lawnchair.icons.picker.IconType
import com.android.launcher3.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class PastelIconPack(context: Context) : IconPack(context, PACKAGE_NAME) {

    override val label: String = context.getString(R.string.pastel_icons)

    init {
        startLoad()
    }

    override fun getIcon(componentName: ComponentName): IconEntry? {
        if (componentName.className.startsWith("leakcanary.")) return null
        val drawableName = PACKAGE_MAP[componentName.packageName] ?: return null
        return IconEntry(packPackageName, drawableName, IconType.Normal)
    }

    override fun getCalendar(componentName: ComponentName): IconEntry? = null
    override fun getClock(entry: IconEntry): ClockMetadata? = null

    override fun getCalendars(): MutableSet<ComponentName> = mutableSetOf()
    override fun getClocks(): MutableSet<ComponentName> = mutableSetOf()

    override fun getIcon(iconEntry: IconEntry, iconDpi: Int): Drawable? {
        val resId = DRAWABLE_MAP[iconEntry.name] ?: return null
        return try {
            ExtendedBitmapDrawable.wrap(
                context.resources,
                ResourcesCompat.getDrawableForDensity(context.resources, resId, iconDpi, null),
                true,
            )
        } catch (_: Resources.NotFoundException) {
            null
        }
    }

    override fun loadInternal() {
    }

    override fun getAllIcons(): Flow<List<IconPickerCategory>> = flow {
        val items = ICONS.map { (name, iconLabel, _) ->
            IconPickerItem(
                packPackageName = packPackageName,
                drawableName = name,
                label = iconLabel,
                type = IconType.Normal,
            )
        }
        emit(listOf(IconPickerCategory(label, items)))
    }.flowOn(Dispatchers.IO)

    private data class BuiltInIcon(
        val name: String,
        val label: String,
        @DrawableRes val resId: Int,
    )

    companion object {
        const val PACKAGE_NAME = "app.lawnchair.icons.pastel"
        const val VERSION = 3

        @DrawableRes
        val PREVIEW_ICON_RES = R.drawable.pastel_icon_flower

        private val ICONS = listOf(
            BuiltInIcon("pastel_icon_a_coins", "A Coins", R.drawable.pastel_icon_a_coins),
            BuiltInIcon("pastel_icon_airbnb", "Airbnb", R.drawable.pastel_icon_airbnb),
            BuiltInIcon("pastel_icon_amazon", "Amazon", R.drawable.pastel_icon_amazon),
            BuiltInIcon("pastel_icon_applock", "App Lock", R.drawable.pastel_icon_applock),
            BuiltInIcon("pastel_icon_audiobooks", "Audiobooks", R.drawable.pastel_icon_audiobooks),
            BuiltInIcon("pastel_icon_authenticator", "Authenticator", R.drawable.pastel_icon_authenticator),
            BuiltInIcon("pastel_icon_battery", "Battery", R.drawable.pastel_icon_battery),
            BuiltInIcon("pastel_icon_bdo", "BDO", R.drawable.pastel_icon_bdo),
            BuiltInIcon("pastel_icon_books", "Books", R.drawable.pastel_icon_books),
            BuiltInIcon("pastel_icon_bpi", "BPI", R.drawable.pastel_icon_bpi),
            BuiltInIcon("pastel_icon_browser", "Browser", R.drawable.pastel_icon_browser),
            BuiltInIcon("pastel_icon_calculator", "Calculator", R.drawable.pastel_icon_calculator),
            BuiltInIcon("pastel_icon_calendar", "Calendar", R.drawable.pastel_icon_calendar),
            BuiltInIcon("pastel_icon_camera", "Camera", R.drawable.pastel_icon_camera),
            BuiltInIcon("pastel_icon_camera_security", "Security Camera", R.drawable.pastel_icon_camera_security),
            BuiltInIcon("pastel_icon_camscanner", "CamScanner", R.drawable.pastel_icon_camscanner),
            BuiltInIcon("pastel_icon_card", "Card", R.drawable.pastel_icon_card),
            BuiltInIcon("pastel_icon_card_shopping", "Card Shopping", R.drawable.pastel_icon_card_shopping),
            BuiltInIcon("pastel_icon_cashapp", "Cash App", R.drawable.pastel_icon_cashapp),
            BuiltInIcon("pastel_icon_castle", "Castle", R.drawable.pastel_icon_castle),
            BuiltInIcon("pastel_icon_cat", "Cat", R.drawable.pastel_icon_cat),
            BuiltInIcon("pastel_icon_chrome", "Chrome", R.drawable.pastel_icon_chrome),
            BuiltInIcon("pastel_icon_clock", "Clock", R.drawable.pastel_icon_clock),
            BuiltInIcon("pastel_icon_compass", "Compass", R.drawable.pastel_icon_compass),
            BuiltInIcon("pastel_icon_contacts", "Contacts", R.drawable.pastel_icon_contacts),
            BuiltInIcon("pastel_icon_crossword", "Crossword", R.drawable.pastel_icon_crossword),
            BuiltInIcon("pastel_icon_deals", "Deals", R.drawable.pastel_icon_deals),
            BuiltInIcon("pastel_icon_delivery", "Delivery", R.drawable.pastel_icon_delivery),
            BuiltInIcon("pastel_icon_discord", "Discord", R.drawable.pastel_icon_discord),
            BuiltInIcon("pastel_icon_doctor", "Doctor", R.drawable.pastel_icon_doctor),
            BuiltInIcon("pastel_icon_downloads", "Downloads", R.drawable.pastel_icon_downloads),
            BuiltInIcon("pastel_icon_drive", "Drive", R.drawable.pastel_icon_drive),
            BuiltInIcon("pastel_icon_duolingo", "Duolingo", R.drawable.pastel_icon_duolingo),
            BuiltInIcon("pastel_icon_earth", "Earth", R.drawable.pastel_icon_earth),
            BuiltInIcon("pastel_icon_edge", "Edge", R.drawable.pastel_icon_edge),
            BuiltInIcon("pastel_icon_egovph", "eGovPH", R.drawable.pastel_icon_egovph),
            BuiltInIcon("pastel_icon_etsy", "Etsy", R.drawable.pastel_icon_etsy),
            BuiltInIcon("pastel_icon_facebook", "Facebook", R.drawable.pastel_icon_facebook),
            BuiltInIcon("pastel_icon_files", "Files", R.drawable.pastel_icon_files),
            BuiltInIcon("pastel_icon_find_hub", "Find Hub", R.drawable.pastel_icon_find_hub),
            BuiltInIcon("pastel_icon_firefox", "Firefox", R.drawable.pastel_icon_firefox),
            BuiltInIcon("pastel_icon_fitness", "Fitness", R.drawable.pastel_icon_fitness),
            BuiltInIcon("pastel_icon_flower", "Flower", R.drawable.pastel_icon_flower),
            BuiltInIcon("pastel_icon_foodpanda", "Foodpanda", R.drawable.pastel_icon_foodpanda),
            BuiltInIcon("pastel_icon_gallery", "Gallery", R.drawable.pastel_icon_gallery),
            BuiltInIcon("pastel_icon_games", "Games", R.drawable.pastel_icon_games),
            BuiltInIcon("pastel_icon_gcash", "GCash", R.drawable.pastel_icon_gcash),
            BuiltInIcon("pastel_icon_gimbal", "Gimbal", R.drawable.pastel_icon_gimbal),
            BuiltInIcon("pastel_icon_github", "GitHub", R.drawable.pastel_icon_github),
            BuiltInIcon("pastel_icon_globe_telecom", "Globe / WiFi", R.drawable.pastel_icon_globe_telecom),
            BuiltInIcon("pastel_icon_google", "Google", R.drawable.pastel_icon_google),
            BuiltInIcon("pastel_icon_google_one", "Google One", R.drawable.pastel_icon_google_one),
            BuiltInIcon("pastel_icon_google_tv", "Google TV", R.drawable.pastel_icon_google_tv),
            BuiltInIcon("pastel_icon_grab", "Grab", R.drawable.pastel_icon_grab),
            BuiltInIcon("pastel_icon_health", "Health", R.drawable.pastel_icon_health),
            BuiltInIcon("pastel_icon_healthcare", "Healthcare", R.drawable.pastel_icon_healthcare),
            BuiltInIcon("pastel_icon_home", "Home", R.drawable.pastel_icon_home),
            BuiltInIcon("pastel_icon_home_credit", "Home Credit", R.drawable.pastel_icon_home_credit),
            BuiltInIcon("pastel_icon_hp", "HP", R.drawable.pastel_icon_hp),
            BuiltInIcon("pastel_icon_iherb", "iHerb", R.drawable.pastel_icon_iherb),
            BuiltInIcon("pastel_icon_instagram", "Instagram", R.drawable.pastel_icon_instagram),
            BuiltInIcon("pastel_icon_jobstreet", "JobStreet", R.drawable.pastel_icon_jobstreet),
            BuiltInIcon("pastel_icon_jollibee", "Jollibee", R.drawable.pastel_icon_jollibee),
            BuiltInIcon("pastel_icon_lalamove", "Lalamove", R.drawable.pastel_icon_lalamove),
            BuiltInIcon("pastel_icon_lens", "Lens", R.drawable.pastel_icon_lens),
            BuiltInIcon("pastel_icon_line", "LINE", R.drawable.pastel_icon_line),
            BuiltInIcon("pastel_icon_linkedin", "LinkedIn", R.drawable.pastel_icon_linkedin),
            BuiltInIcon("pastel_icon_location", "Location", R.drawable.pastel_icon_location),
            BuiltInIcon("pastel_icon_m_crown", "M Crown", R.drawable.pastel_icon_m_crown),
            BuiltInIcon("pastel_icon_magic", "Magic", R.drawable.pastel_icon_magic),
            BuiltInIcon("pastel_icon_mail", "Mail", R.drawable.pastel_icon_mail),
            BuiltInIcon("pastel_icon_maps", "Maps", R.drawable.pastel_icon_maps),
            BuiltInIcon("pastel_icon_mcdelivery", "McDelivery", R.drawable.pastel_icon_mcdelivery),
            BuiltInIcon("pastel_icon_mcdonalds", "McDonald's", R.drawable.pastel_icon_mcdonalds),
            BuiltInIcon("pastel_icon_medical_ecg", "Medical ECG", R.drawable.pastel_icon_medical_ecg),
            BuiltInIcon("pastel_icon_medical_heart", "Medical Heart", R.drawable.pastel_icon_medical_heart),
            BuiltInIcon("pastel_icon_meet", "Meet", R.drawable.pastel_icon_meet),
            BuiltInIcon("pastel_icon_merriam_webster", "Merriam-Webster", R.drawable.pastel_icon_merriam_webster),
            BuiltInIcon("pastel_icon_messages", "Messages", R.drawable.pastel_icon_messages),
            BuiltInIcon("pastel_icon_messenger", "Messenger", R.drawable.pastel_icon_messenger),
            BuiltInIcon("pastel_icon_music", "Music", R.drawable.pastel_icon_music),
            BuiltInIcon("pastel_icon_netflix", "Netflix", R.drawable.pastel_icon_netflix),
            BuiltInIcon("pastel_icon_nfc_chat", "NFC / Chat", R.drawable.pastel_icon_nfc_chat),
            BuiltInIcon("pastel_icon_notes", "Notes", R.drawable.pastel_icon_notes),
            BuiltInIcon("pastel_icon_notion", "Notion", R.drawable.pastel_icon_notion),
            BuiltInIcon("pastel_icon_nutrition", "Nutrition", R.drawable.pastel_icon_nutrition),
            BuiltInIcon("pastel_icon_p_bubble", "P Bubble", R.drawable.pastel_icon_p_bubble),
            BuiltInIcon("pastel_icon_paint", "Paint", R.drawable.pastel_icon_paint),
            BuiltInIcon("pastel_icon_passkey", "Passkey", R.drawable.pastel_icon_passkey),
            BuiltInIcon("pastel_icon_paypal", "PayPal", R.drawable.pastel_icon_paypal),
            BuiltInIcon("pastel_icon_period_tracker", "Period Tracker", R.drawable.pastel_icon_period_tracker),
            BuiltInIcon("pastel_icon_phone", "Phone", R.drawable.pastel_icon_phone),
            BuiltInIcon("pastel_icon_photos", "Photos", R.drawable.pastel_icon_photos),
            BuiltInIcon("pastel_icon_piano", "Piano", R.drawable.pastel_icon_piano),
            BuiltInIcon("pastel_icon_picsart", "Picsart", R.drawable.pastel_icon_picsart),
            BuiltInIcon("pastel_icon_pinterest", "Pinterest", R.drawable.pastel_icon_pinterest),
            BuiltInIcon("pastel_icon_play_store", "Play Store", R.drawable.pastel_icon_play_store),
            BuiltInIcon("pastel_icon_podcast", "Podcast", R.drawable.pastel_icon_podcast),
            BuiltInIcon("pastel_icon_r_compass", "R Compass", R.drawable.pastel_icon_r_compass),
            BuiltInIcon("pastel_icon_readera", "ReadEra", R.drawable.pastel_icon_readera),
            BuiltInIcon("pastel_icon_recorder", "Recorder", R.drawable.pastel_icon_recorder),
            BuiltInIcon("pastel_icon_reddit", "Reddit", R.drawable.pastel_icon_reddit),
            BuiltInIcon("pastel_icon_remote", "Remote", R.drawable.pastel_icon_remote),
            BuiltInIcon("pastel_icon_remote_desktop", "Remote Desktop", R.drawable.pastel_icon_remote_desktop),
            BuiltInIcon("pastel_icon_safety", "Safety", R.drawable.pastel_icon_safety),
            BuiltInIcon("pastel_icon_savings", "Savings", R.drawable.pastel_icon_savings),
            BuiltInIcon("pastel_icon_scanner", "Scanner", R.drawable.pastel_icon_scanner),
            BuiltInIcon("pastel_icon_scooter", "Scooter", R.drawable.pastel_icon_scooter),
            BuiltInIcon("pastel_icon_security_lock", "Security Lock", R.drawable.pastel_icon_security_lock),
            BuiltInIcon("pastel_icon_settings", "Settings", R.drawable.pastel_icon_settings),
            BuiltInIcon("pastel_icon_shazam", "Shazam", R.drawable.pastel_icon_shazam),
            BuiltInIcon("pastel_icon_shopee", "Shopee", R.drawable.pastel_icon_shopee),
            BuiltInIcon("pastel_icon_shopping_cart", "Shopping Cart", R.drawable.pastel_icon_shopping_cart),
            BuiltInIcon("pastel_icon_shopping_share", "Shopping Share", R.drawable.pastel_icon_shopping_share),
            BuiltInIcon("pastel_icon_sim_toolkit", "SIM / Tools", R.drawable.pastel_icon_sim_toolkit),
            BuiltInIcon("pastel_icon_slack", "Slack", R.drawable.pastel_icon_slack),
            BuiltInIcon("pastel_icon_smart_burst", "Smart", R.drawable.pastel_icon_smart_burst),
            BuiltInIcon("pastel_icon_smart_home", "Smart Home", R.drawable.pastel_icon_smart_home),
            BuiltInIcon("pastel_icon_snapchat", "Snapchat", R.drawable.pastel_icon_snapchat),
            BuiltInIcon("pastel_icon_soundcloud", "SoundCloud", R.drawable.pastel_icon_soundcloud),
            BuiltInIcon("pastel_icon_spotify", "Spotify", R.drawable.pastel_icon_spotify),
            BuiltInIcon("pastel_icon_starbucks", "Starbucks", R.drawable.pastel_icon_starbucks),
            BuiltInIcon("pastel_icon_steam", "Steam", R.drawable.pastel_icon_steam),
            BuiltInIcon("pastel_icon_store", "Store", R.drawable.pastel_icon_store),
            BuiltInIcon("pastel_icon_support", "Support", R.drawable.pastel_icon_support),
            BuiltInIcon("pastel_icon_t_coin", "T Coin", R.drawable.pastel_icon_t_coin),
            BuiltInIcon("pastel_icon_teams", "Teams", R.drawable.pastel_icon_teams),
            BuiltInIcon("pastel_icon_telegram", "Telegram", R.drawable.pastel_icon_telegram),
            BuiltInIcon("pastel_icon_threads", "Threads", R.drawable.pastel_icon_threads),
            BuiltInIcon("pastel_icon_tiktok", "TikTok", R.drawable.pastel_icon_tiktok),
            BuiltInIcon("pastel_icon_transfer", "Transfer", R.drawable.pastel_icon_transfer),
            BuiltInIcon("pastel_icon_translate", "Translate", R.drawable.pastel_icon_translate),
            BuiltInIcon("pastel_icon_twitch", "Twitch", R.drawable.pastel_icon_twitch),
            BuiltInIcon("pastel_icon_uber", "Uber", R.drawable.pastel_icon_uber),
            BuiltInIcon("pastel_icon_ufo", "UFO", R.drawable.pastel_icon_ufo),
            BuiltInIcon("pastel_icon_unionbank", "UnionBank", R.drawable.pastel_icon_unionbank),
            BuiltInIcon("pastel_icon_vault", "Vault", R.drawable.pastel_icon_vault),
            BuiltInIcon("pastel_icon_video_editor", "Video Editor", R.drawable.pastel_icon_video_editor),
            BuiltInIcon("pastel_icon_videos", "Videos", R.drawable.pastel_icon_videos),
            BuiltInIcon("pastel_icon_vpn_shield", "VPN / Security", R.drawable.pastel_icon_vpn_shield),
            BuiltInIcon("pastel_icon_vybe", "VYBE", R.drawable.pastel_icon_vybe),
            BuiltInIcon("pastel_icon_wallet", "Wallet", R.drawable.pastel_icon_wallet),
            BuiltInIcon("pastel_icon_watsons", "Watsons", R.drawable.pastel_icon_watsons),
            BuiltInIcon("pastel_icon_weather", "Weather", R.drawable.pastel_icon_weather),
            BuiltInIcon("pastel_icon_weight", "Weight", R.drawable.pastel_icon_weight),
            BuiltInIcon("pastel_icon_whatsapp", "WhatsApp", R.drawable.pastel_icon_whatsapp),
            BuiltInIcon("pastel_icon_word", "Word / Docs", R.drawable.pastel_icon_word),
            BuiltInIcon("pastel_icon_workout", "Workout", R.drawable.pastel_icon_workout),
            BuiltInIcon("pastel_icon_x", "X", R.drawable.pastel_icon_x),
            BuiltInIcon("pastel_icon_x_pastel", "X Pastel", R.drawable.pastel_icon_x_pastel),
            BuiltInIcon("pastel_icon_youtube", "YouTube", R.drawable.pastel_icon_youtube),
            BuiltInIcon("pastel_icon_yt_music", "YT Music", R.drawable.pastel_icon_yt_music),
            BuiltInIcon("pastel_icon_zepp", "Zepp", R.drawable.pastel_icon_zepp),
            BuiltInIcon("pastel_icon_zoom", "Zoom", R.drawable.pastel_icon_zoom),
        )

        private val DRAWABLE_MAP = ICONS.associate { it.name to it.resId }

        private val PACKAGE_MAP = mapOf(
            // Camera
            "com.android.camera" to "pastel_icon_camera",
            "com.android.camera2" to "pastel_icon_camera",
            "com.google.android.GoogleCamera" to "pastel_icon_camera",
            "com.sec.android.app.camera" to "pastel_icon_camera",
            "com.oplus.camera" to "pastel_icon_camera",
            "com.oneplus.camera" to "pastel_icon_camera",
            "org.lineageos.aperture" to "pastel_icon_camera",
            // Gallery
            "com.android.gallery3d" to "pastel_icon_gallery",
            "com.sec.android.gallery3d" to "pastel_icon_gallery",
            "com.oneplus.gallery" to "pastel_icon_gallery",
            "com.coloros.gallery3d" to "pastel_icon_gallery",
            "com.google.android.apps.photosgo" to "pastel_icon_gallery",
            "com.simplemobiletools.gallery.pro" to "pastel_icon_gallery",
            "org.fossify.gallery" to "pastel_icon_gallery",
            // Photos
            "com.google.android.apps.photos" to "pastel_icon_photos",
            // Music & YT Music
            "com.android.music" to "pastel_icon_music",
            "com.apple.android.music" to "pastel_icon_music",
            "com.sec.android.app.music" to "pastel_icon_music",
            "com.google.android.apps.youtube.music" to "pastel_icon_yt_music",
            // Mail
            "com.google.android.gm" to "pastel_icon_mail",
            "com.android.email" to "pastel_icon_mail",
            "com.microsoft.office.outlook" to "pastel_icon_mail",
            "ch.protonmail.android" to "pastel_icon_mail",
            "com.fsck.k9" to "pastel_icon_mail",
            "net.thunderbird.android" to "pastel_icon_mail",
            // Settings
            "com.android.settings" to "pastel_icon_settings",
            // Notes
            "com.google.android.keep" to "pastel_icon_notes",
            "com.samsung.android.app.notes" to "pastel_icon_notes",
            "com.oneplus.note" to "pastel_icon_notes",
            "com.google.android.apps.docs.editors.docs" to "pastel_icon_notes",
            "com.evernote" to "pastel_icon_notes",
            "md.obsidian" to "pastel_icon_notes",
            // Browsers (Chrome, Firefox, Edge have dedicated icons)
            "com.android.chrome" to "pastel_icon_chrome",
            "com.chrome.beta" to "pastel_icon_chrome",
            "com.chrome.dev" to "pastel_icon_chrome",
            "org.mozilla.firefox" to "pastel_icon_firefox",
            "com.microsoft.emmx" to "pastel_icon_edge",
            "com.android.browser" to "pastel_icon_browser",
            "com.brave.browser" to "pastel_icon_browser",
            "com.sec.android.app.sbrowser" to "pastel_icon_browser",
            "com.opera.browser" to "pastel_icon_browser",
            "com.vivaldi.browser" to "pastel_icon_browser",
            // Weather
            "com.google.android.apps.weather" to "pastel_icon_weather",
            "com.sec.android.daemonapp" to "pastel_icon_weather",
            "net.oneplus.weather" to "pastel_icon_weather",
            "com.coloros.weather2" to "pastel_icon_weather",
            "com.accuweather.android" to "pastel_icon_weather",
            "com.weather.Weather" to "pastel_icon_weather",
            "org.breezyweather" to "pastel_icon_weather",
            // Calendar
            "com.google.android.calendar" to "pastel_icon_calendar",
            "com.android.calendar" to "pastel_icon_calendar",
            "com.samsung.android.calendar" to "pastel_icon_calendar",
            "org.fossify.calendar" to "pastel_icon_calendar",
            // Messages & Phone
            "com.google.android.apps.messaging" to "pastel_icon_messages",
            "com.android.messaging" to "pastel_icon_messages",
            "com.android.mms" to "pastel_icon_messages",
            "com.samsung.android.messaging" to "pastel_icon_messages",
            "org.thoughtcrime.securesms" to "pastel_icon_messages",
            "com.google.android.dialer" to "pastel_icon_phone",
            "com.android.dialer" to "pastel_icon_phone",
            "com.samsung.android.dialer" to "pastel_icon_phone",
            "com.oneplus.dialer" to "pastel_icon_phone",
            // Flower / Launcher & Wallpapers
            "app.lawnchair" to "pastel_icon_flower",
            "app.lawnchair.debug" to "pastel_icon_flower",
            "app.lawnchair.play" to "pastel_icon_flower",
            "app.lawnchair.play.debug" to "pastel_icon_flower",
            "app.lawnchair.nightly" to "pastel_icon_flower",
            "com.google.android.apps.wallpaper" to "pastel_icon_flower",
            // Contacts
            "com.google.android.contacts" to "pastel_icon_contacts",
            "com.android.contacts" to "pastel_icon_contacts",
            "com.samsung.android.app.contacts" to "pastel_icon_contacts",
            "org.fossify.contacts" to "pastel_icon_contacts",
            // Clock
            "com.google.android.deskclock" to "pastel_icon_clock",
            "com.android.deskclock" to "pastel_icon_clock",
            "com.sec.android.app.clockpackage" to "pastel_icon_clock",
            "com.oneplus.deskclock" to "pastel_icon_clock",
            "com.coloros.alarmclock" to "pastel_icon_clock",
            "org.fossify.clock" to "pastel_icon_clock",
            // Store / Shopping / Shopee / Lazada / iHerb
            "com.ebay.mobile" to "pastel_icon_store",
            "org.fdroid.fdroid" to "pastel_icon_store",
            "com.ikea.ikano.store" to "pastel_icon_store",
            "com.shopee.ph" to "pastel_icon_shopee",
            "com.shopee.id" to "pastel_icon_shopee",
            "com.shopee.my" to "pastel_icon_shopee",
            "com.shopee.sg" to "pastel_icon_shopee",
            "com.lazada.android" to "pastel_icon_shopping_cart",
            "com.iherb" to "pastel_icon_iherb",
            // Magic / AI
            "com.google.android.apps.bard" to "pastel_icon_magic",
            "com.openai.chatgpt" to "pastel_icon_magic",
            // Wallet & Finance & PH Banks
            "com.google.android.apps.walletnfcrel" to "pastel_icon_wallet",
            "com.google.android.apps.nbu.paisa.user" to "pastel_icon_wallet",
            "com.samsung.android.spay" to "pastel_icon_wallet",
            "com.globe.gcash.android" to "pastel_icon_gcash",
            "ph.com.bdo.retail" to "pastel_icon_bdo",
            "com.bdo.retail" to "pastel_icon_bdo",
            "com.bpi.ng.mobilebanking" to "pastel_icon_bpi",
            "com.bpi.vybe" to "pastel_icon_vybe",
            "com.unionbankph.online" to "pastel_icon_unionbank",
            "ph.homecredit.myhomecredit" to "pastel_icon_home_credit",
            // Files, Drive, Downloads, Scanner, Word/Sheets
            "com.google.android.apps.nbu.files" to "pastel_icon_files",
            "com.google.android.documentsui" to "pastel_icon_files",
            "com.android.documentsui" to "pastel_icon_files",
            "com.sec.android.app.myfiles" to "pastel_icon_files",
            "com.oneplus.filemanager" to "pastel_icon_files",
            "com.coloros.filemanager" to "pastel_icon_files",
            "com.mixplorer" to "pastel_icon_files",
            "pl.solidexplorer2" to "pastel_icon_files",
            "com.google.android.apps.docs" to "pastel_icon_drive",
            "org.proninyaroslav.libretorrent" to "pastel_icon_downloads",
            "andes.oplus.documentsreader" to "pastel_icon_scanner",
            "com.intsig.camscanner" to "pastel_icon_camscanner",
            "cn.wps.moffice_eng" to "pastel_icon_word",
            "com.microsoft.office.word" to "pastel_icon_word",
            "com.google.android.apps.docs.editors.sheets" to "pastel_icon_word",
            // Calculator
            "com.google.android.calculator" to "pastel_icon_calculator",
            "com.android.calculator2" to "pastel_icon_calculator",
            "com.sec.android.app.popupcalculator" to "pastel_icon_calculator",
            "com.oneplus.calculator" to "pastel_icon_calculator",
            "com.coloros.calculator" to "pastel_icon_calculator",
            "org.fossify.calculator" to "pastel_icon_calculator",
            // Health, Fitness & Zepp
            "com.google.android.apps.healthdata" to "pastel_icon_health",
            "com.google.android.apps.fitness" to "pastel_icon_fitness",
            "com.sec.android.app.shealth" to "pastel_icon_fitness",
            "com.fitbit.FitbitMobile" to "pastel_icon_fitness",
            "com.strava" to "pastel_icon_fitness",
            "com.huami.watch.hmwatchmanager" to "pastel_icon_zepp",
            // Google Suite (Google, Find Hub, One, TV, Home, Lens, Meet)
            "com.google.android.googlequicksearchbox" to "pastel_icon_google",
            "com.google.android.apps.adm" to "pastel_icon_find_hub",
            "com.google.android.apps.subscriptions.red" to "pastel_icon_google_one",
            "com.google.android.videos" to "pastel_icon_google_tv",
            "com.google.android.apps.chromecast.app" to "pastel_icon_home",
            "com.google.ar.lens" to "pastel_icon_lens",
            "com.coloros.ocrscanner" to "pastel_icon_lens",
            "com.google.android.apps.tachyon" to "pastel_icon_meet",
            "com.google.android.apps.meetings" to "pastel_icon_meet",
            // YouTube & Videos
            "com.google.android.youtube" to "pastel_icon_youtube",
            "app.revanced.android.youtube" to "pastel_icon_youtube",
            "com.coloros.video" to "pastel_icon_videos",
            "org.videolan.vlc" to "pastel_icon_videos",
            // Social & Messaging
            "com.instagram.android" to "pastel_icon_instagram",
            "com.zhiliaoapp.musically" to "pastel_icon_tiktok",
            "com.ss.android.ugc.trill" to "pastel_icon_tiktok",
            "com.whatsapp" to "pastel_icon_whatsapp",
            "com.whatsapp.w4b" to "pastel_icon_whatsapp",
            "com.pinterest" to "pastel_icon_pinterest",
            "com.spotify.music" to "pastel_icon_spotify",
            "com.spotify.lite" to "pastel_icon_spotify",
            "com.snapchat.android" to "pastel_icon_snapchat",
            "com.netflix.mediaclient" to "pastel_icon_netflix",
            "com.google.android.apps.maps" to "pastel_icon_maps",
            "com.waze" to "pastel_icon_maps",
            "com.discord" to "pastel_icon_discord",
            "org.telegram.messenger" to "pastel_icon_telegram",
            "org.telegram.messenger.web" to "pastel_icon_telegram",
            "org.thunderdog.challegram" to "pastel_icon_telegram",
            "com.facebook.orca" to "pastel_icon_messenger",
            "com.facebook.mlite" to "pastel_icon_messenger",
            "com.reddit.frontpage" to "pastel_icon_reddit",
            "tv.twitch.android.app" to "pastel_icon_twitch",
            "jp.naver.line.android" to "pastel_icon_line",
            "com.viber.voip" to "pastel_icon_nfc_chat",
            // Amazon, PayPal, Paint, Play Store
            "com.amazon.mShop.android.shopping" to "pastel_icon_amazon",
            "in.amazon.mShop.android.shopping" to "pastel_icon_amazon",
            "com.paypal.android.p2pmobile" to "pastel_icon_paypal",
            "jp.ne.ibis.ibispaintx.app" to "pastel_icon_paint",
            "com.adsk.sketchbook" to "pastel_icon_paint",
            "com.canva.editor" to "pastel_icon_paint",
            "ginlemon.iconpackstudio" to "pastel_icon_paint",
            "com.picsart.studio" to "pastel_icon_picsart",
            "com.android.vending" to "pastel_icon_play_store",
            // Facebook, X, Etsy, Duolingo, Slack, LinkedIn, Airbnb, Uber/Grab, Teams, Zoom, Threads, Notion
            "com.facebook.katana" to "pastel_icon_facebook",
            "com.facebook.lite" to "pastel_icon_facebook",
            "com.twitter.android" to "pastel_icon_x",
            "com.etsy.android" to "pastel_icon_etsy",
            "com.duolingo" to "pastel_icon_duolingo",
            "com.Slack" to "pastel_icon_slack",
            "com.linkedin.android" to "pastel_icon_linkedin",
            "com.airbnb.android" to "pastel_icon_airbnb",
            "com.ubercab" to "pastel_icon_uber",
            "me.lyft.android" to "pastel_icon_uber",
            "com.grabtaxi.passenger" to "pastel_icon_grab",
            "com.microsoft.teams" to "pastel_icon_teams",
            "us.zoom.videomeetings" to "pastel_icon_zoom",
            "com.instagram.barcelona" to "pastel_icon_threads",
            "notion.id" to "pastel_icon_notion",
            // Cash App, SoundCloud, Video Editor, Shazam
            "com.squareup.cash" to "pastel_icon_cashapp",
            "com.venmo" to "pastel_icon_cashapp",
            "com.soundcloud.android" to "pastel_icon_soundcloud",
            "com.lemon.lvoverseas" to "pastel_icon_video_editor",
            "com.camerasideas.instashot" to "pastel_icon_video_editor",
            "com.nexstreaming.app.kinemasterfree" to "pastel_icon_video_editor",
            "com.shazam.android" to "pastel_icon_shazam",
            // Books, ReadEra, Audiobooks, Dictionary, Translate, Steam
            "com.google.android.apps.books" to "pastel_icon_books",
            "com.amazon.kindle" to "pastel_icon_books",
            "org.readera" to "pastel_icon_readera",
            "com.gitlab.mudlej.MjPdfReader" to "pastel_icon_readera",
            "com.audible.application" to "pastel_icon_audiobooks",
            "com.librofm.android" to "pastel_icon_audiobooks",
            "ak.alizandro.smartaudiobookplayer" to "pastel_icon_audiobooks",
            "com.merriamwebster" to "pastel_icon_merriam_webster",
            "com.google.android.apps.translate" to "pastel_icon_translate",
            "com.coloros.translate" to "pastel_icon_translate",
            "com.deepl.mobiletranslator" to "pastel_icon_translate",
            "com.valvesoftware.android.steam.community" to "pastel_icon_steam",
            // Food & Delivery (PH & Global)
            "com.global.foodpanda.android" to "pastel_icon_foodpanda",
            "com.jollibee.loyalty" to "pastel_icon_jollibee",
            "com.mcdonalds.app" to "pastel_icon_mcdonalds",
            "com.mcdonalds.mobileapp" to "pastel_icon_mcdelivery",
            "com.starbucks.mobilecard" to "pastel_icon_starbucks",
            "com.starbucks.ph" to "pastel_icon_starbucks",
            "com.watsons.ph" to "pastel_icon_watsons",
            "com.lalamove.global.messenger.client" to "pastel_icon_lalamove",
            // Smart Home, Security, VPN, Dev, Piano, Recorder, Games, Utilities
            "com.tplink.iot" to "pastel_icon_camera_security",
            "com.tplink.kasa_android" to "pastel_icon_smart_home",
            "com.tcl.magiconnectfree" to "pastel_icon_remote",
            "com.cloudflare.onedotonedotonedotone" to "pastel_icon_vpn_shield",
            "com.google.android.apps.authenticator2" to "pastel_icon_authenticator",
            "com.x8bit.bitwarden" to "pastel_icon_passkey",
            "com.github.android" to "pastel_icon_github",
            "com.hp.printercontrol" to "pastel_icon_hp",
            "com.oplus.games" to "pastel_icon_games",
            "com.google.android.play.games" to "pastel_icon_games",
            "com.oneplus.backuprestore" to "pastel_icon_transfer",
            "net.oneplus.forums" to "pastel_icon_support",
            "eu.sisik.hackendebug" to "pastel_icon_sim_toolkit",
            "abdelrahman.wifianalyzerpro" to "pastel_icon_globe_telecom",
            "com.oneplus.soundrecorder" to "pastel_icon_recorder",
            "com.google.android.apps.recorder" to "pastel_icon_recorder",
            "com.android.soundrecorder" to "pastel_icon_recorder",
            "com.joytunes.simplypiano" to "pastel_icon_piano",
            "com.us.pianomarvel.google" to "pastel_icon_piano",
            "com.example.pianotutor" to "pastel_icon_piano",
            "egov.app" to "pastel_icon_egovph",
        )
    }
}
