package com.nexura.messenger

import android.Manifest
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import java.util.Calendar
import java.util.concurrent.TimeUnit
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils
import java.util.Locale
import java.util.UUID
import java.io.IOException
import org.json.JSONObject
import android.os.Build
import android.net.Uri
import android.media.MediaRecorder
import android.media.MediaPlayer
import android.media.MediaMetadataRetriever
import android.graphics.Bitmap
import android.view.LayoutInflater
import java.io.File
import android.widget.MediaController
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.NotificationManagerCompat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.nexura.messenger.media.AudioTranscriber
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexura.messenger.data.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import com.google.firebase.messaging.FirebaseMessaging

private val Bg = Color(0xFF0B0914)
private val Surface1 = Color(0xFF151126)
private val Surface2 = Color(0xFF211A35)
private val Accent = Color(0xFF9B6BFF)
private val Accent2 = Color(0xFF6842D8)
private val MainText = Color(0xFFF5F7FB)
private val SecondaryText = Color(0xFFA4AFBF)
private val Danger = Color(0xFFFF858D)
private val Success = Color(0xFF8DDEB0)

private data class DeviceContact(val name: String, val phone: String, val match: ContactMatch? = null)

class MainActivity : ComponentActivity() {
    private var incomingDeepLink by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        incomingDeepLink = intent?.data
        val store = SessionStore(this)
        val api = NexuraApi(store, applicationContext)
        setContent { NexuraApp(api, store, incomingDeepLink) }
    }

    override fun onStart() {
        super.onStart()
        getSharedPreferences("nexura_runtime", MODE_PRIVATE).edit().putBoolean("activity_visible", true).apply()
    }

    override fun onStop() {
        getSharedPreferences("nexura_runtime", MODE_PRIVATE).edit().putBoolean("activity_visible", false).apply()
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingDeepLink = intent.data
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun NexuraApp(api: NexuraApi, store: SessionStore, authCallback: Uri?) {
    val context = LocalContext.current
    // Honor 10i-class devices have limited memory/CPU headroom; use lighter refresh and scrolling.
    val lowRamDevice = remember {
        (context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager).isLowRamDevice
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) { if (Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
    val scope = rememberCoroutineScope()
    val realtimeClient = remember(store) { SupabaseMessagesRealtime(store) }
    val localCache = remember(context) { LocalCacheStore(context.applicationContext) }
    var signedIn by remember { mutableStateOf(!store.accessToken.isNullOrBlank() || !store.refreshToken.isNullOrBlank()) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var registerUsername by remember { mutableStateOf("") }
    var usernameDraft by remember { mutableStateOf("") }
    var usernameSetupRequired by remember { mutableStateOf(false) }
    var savingUsername by remember { mutableStateOf(false) }
    var register by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var phoneCode by remember { mutableStateOf("") }
    var smsSent by remember { mutableStateOf(false) }
    var phoneMode by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var chats by remember { mutableStateOf(emptyList<ChatItem>()) }
    var selected by remember { mutableStateOf<ChatItem?>(null) }

    // Avoid showing a push for the conversation the user is already reading.
    // The Activity visibility flag ensures this never suppresses notifications in the background.
    LaunchedEffect(selected?.id) {
        context.getSharedPreferences("nexura_runtime", Context.MODE_PRIVATE)
            .edit().putString("active_conversation_id", selected?.id).apply()
    }
    var messages by remember { mutableStateOf(emptyList<MessageItem>()) }
    var messageReactions by remember { mutableStateOf(emptyMap<String, List<MessageReaction>>()) }
    var pinnedMessageId by remember { mutableStateOf<String?>(null) }
    var peerReadReceiptAt by remember { mutableStateOf<String?>(null) }
    var canManagePins by remember { mutableStateOf(false) }
    var lastSyncedMessageTimestamp by remember { mutableStateOf<String?>(null) }
    var lastSyncedMessageId by remember { mutableStateOf<String?>(null) }
    var realtimeConnected by remember(selected?.id) { mutableStateOf(false) }
    var hasMoreMessages by remember { mutableStateOf(false) }
    var loadingOlderMessages by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var chatSearchOpen by remember { mutableStateOf(false) }
    var chatSearchQuery by remember { mutableStateOf("") }
    var users by remember { mutableStateOf(emptyList<UserItem>()) }
    var contactsUsers by remember { mutableStateOf(emptyList<UserItem>()) }
    var contactsSearch by remember { mutableStateOf("") }
    var contactsLoading by remember { mutableStateOf(false) }
    var contactsOffset by remember { mutableIntStateOf(0) }
    var contactsHasMore by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var openingDirectUserId by remember { mutableStateOf<String?>(null) }
    var settingsOpen by remember { mutableStateOf(false) }
    // User-controlled motion profile: full, minimal, or disabled.
    var motionMode by remember {
        mutableStateOf(context.getSharedPreferences("nexura_ui_preferences", Context.MODE_PRIVATE)
            .getString("motion_mode", "full") ?: "full")
    }
    val motionEnabled = motionMode != "off"
    val motionDuration = when (motionMode) { "minimal" -> 120; "off" -> 0; else -> 260 }
    var lowDataMode by remember {
        mutableStateOf(context.getSharedPreferences("nexura_network", Context.MODE_PRIVATE)
            .getBoolean("low_data_mode", false))
    }
    var homeTab by remember { mutableStateOf("chats") }
    var deviceContacts by remember { mutableStateOf(emptyList<DeviceContact>()) }
    var syncingContacts by remember { mutableStateOf(false) }
    var contactsSynced by remember { mutableStateOf(false) }
    var contactsError by remember { mutableStateOf("") }
    var chatFilter by remember { mutableStateOf("") }
    var chatListFilter by remember { mutableStateOf("all") }
    var chatSortMode by remember { mutableStateOf("date") }
    var chatSortMenuExpanded by remember { mutableStateOf(false) }
    var refreshingChats by remember { mutableStateOf(false) }
    val favoriteChatIds = remember(store.userId) {
        val prefs = context.getSharedPreferences("nexura_chat_prefs_${store.userId.orEmpty()}", 0)
        mutableStateListOf<String>().apply { addAll(prefs.getStringSet("favorite_chat_ids", emptySet()).orEmpty()) }
    }
    val chatDrafts = remember { mutableStateMapOf<String, String>() }
    val chatPreviews = remember { mutableStateMapOf<String, String>() }
    var showChatFilter by remember { mutableStateOf(false) }
    var homeMenuExpanded by remember { mutableStateOf(false) }
    var openMessageMenu by remember { mutableStateOf<String?>(null) }
    var reactionPickerFor by remember { mutableStateOf<String?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showTerminateOthersDialog by remember { mutableStateOf(false) }
    val messageDelivery = remember { mutableStateMapOf<String, String>() }
    val failedMessageRetries = remember { mutableStateMapOf<String, Triple<ChatItem, String, String?>>() }
    val failedMediaRetries = remember { mutableStateMapOf<String, Triple<ChatItem, Uri, Pair<String, String?>>>() }
    val messageSendMutex = remember { Mutex() }
    // Serialize Realtime event sync with reconnect catch-up to avoid duplicate unread increments.
    val conversationSyncMutex = remember { Mutex() }
    var sendingImage by remember { mutableStateOf(false) }
    var pendingMediaUri by remember { mutableStateOf<Uri?>(null) }
    var peerTyping by remember { mutableStateOf(false) }
    var pendingDownloadFile by remember { mutableStateOf<File?>(null) }
    var mediaViewerUri by remember { mutableStateOf<Uri?>(null) }
    var mediaViewerType by remember { mutableStateOf("image") }
    var mediaViewerMuted by remember { mutableStateOf(false) }
    var mediaViewerItems by remember { mutableStateOf(emptyList<MessageItem>()) }
    var mediaViewerIndex by remember { mutableIntStateOf(0) }
    var chatGallery by remember { mutableStateOf<List<MessageItem>?>(null) }
    var galleryCategory by remember { mutableStateOf("Все") }
    var scrollToMessageId by remember { mutableStateOf<String?>(null) }
    var chatThemeOpen by remember { mutableStateOf(false) }
    var showChatOptionsMenu by remember { mutableStateOf(false) }
    var showChatModeDialog by remember { mutableStateOf(false) }
    var changingChatMode by remember { mutableStateOf(false) }
    var chatWallpaperColor by remember { mutableStateOf(Color(0xFF100C1D)) }
    var chatWallpaperId by remember { mutableStateOf("midnight") }
    var chatWallpaperImage by remember { mutableStateOf<String?>(null) }
    var chatBubbleColor by remember { mutableStateOf(Color(0xFF6945C7)) }
    var recordingVoice by remember { mutableStateOf(false) }
    var voiceRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var voiceFile by remember { mutableStateOf<File?>(null) }
    var profileName by remember { mutableStateOf("") }
    var profileUsername by remember { mutableStateOf("") }
    var profileAvatar by remember { mutableStateOf("🙂") }
    var profileBio by remember { mutableStateOf("") }
    var profileAge by remember { mutableStateOf("") }
    var profileEmail by remember { mutableStateOf("") }
    var profilePhotoUri by remember { mutableStateOf<Uri?>(null) }
    var profileBannerUrl by remember { mutableStateOf("") }
    var bannerPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var savingProfile by remember { mutableStateOf(false) }
    var showOnlineStatus by remember { mutableStateOf(true) }
    var readReceiptsEnabled by remember { mutableStateOf(true) }
    var notificationPrefs by remember { mutableStateOf(NotificationPreferences()) }
    var savingNotificationPrefs by remember { mutableStateOf(false) }
    var currentChatMuted by remember { mutableStateOf(false) }
    var showMuteChatDialog by remember { mutableStateOf(false) }
    var savingChatMute by remember { mutableStateOf(false) }
    var blockedUsers by remember { mutableStateOf(emptyList<UserItem>()) }
    var ownE2eeDevices by remember { mutableStateOf(emptyList<E2eeRemoteDevice>()) }
    var deviceToRevoke by remember { mutableStateOf<E2eeRemoteDevice?>(null) }
    var viewedPresence by remember { mutableStateOf<UserPresence?>(null) }
    var chatPresence by remember { mutableStateOf<UserPresence?>(null) }
    var confirmBlockProfile by remember { mutableStateOf<UserProfile?>(null) }
    var savingPrivacy by remember { mutableStateOf(false) }
    val changeCurrentChatMute: (Long?) -> Unit = { durationMs ->
        val chatId = selected?.id
        if (chatId != null) {
            val mutedUntil = when (durationMs) {
                null -> null
                Long.MAX_VALUE -> "9999-12-31T23:59:59.999Z"
                else -> java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US)
                    .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
                    .format(java.util.Date(System.currentTimeMillis() + durationMs))
            }
            savingChatMute = true
            scope.launch {
                try {
                    api.setConversationMutedUntil(chatId, mutedUntil)
                    currentChatMuted = durationMs != null
                    showMuteChatDialog = false
                    notice = if (durationMs == null) "Уведомления этого чата включены." else "Уведомления этого чата отключены."
                } catch (e: Exception) {
                    error = e.message ?: "Не удалось изменить уведомления чата"
                } finally { savingChatMute = false }
            }
        }
    }
    var viewedProfile by remember { mutableStateOf<UserProfile?>(null) }
    var profileMedia by remember { mutableStateOf(emptyList<MessageItem>()) }
    var viewedProfilePhotos by remember { mutableStateOf(emptyList<SocialMediaItem>()) }
    var viewedProfileStories by remember { mutableStateOf(emptyList<SocialMediaItem>()) }
    var socialStories by remember { mutableStateOf(emptyList<SocialMediaItem>()) }
    var socialPhotos by remember { mutableStateOf(emptyList<SocialMediaItem>()) }
    var socialArchive by remember { mutableStateOf(emptyList<SocialMediaItem>()) }
    var socialArchiveOpen by remember { mutableStateOf(false) }
    var socialBusy by remember { mutableStateOf(false) }
    var socialCaption by remember { mutableStateOf("") }
    var selectedSocialPhoto by remember { mutableStateOf<SocialMediaItem?>(null) }
    var selectedSocialStory by remember { mutableStateOf<SocialMediaItem?>(null) }
    var socialStoryQueue by remember { mutableStateOf(emptyList<SocialMediaItem>()) }
    var storyMuted by remember { mutableStateOf(true) }
    var mediaViewerStoryNext by remember { mutableStateOf<SocialMediaItem?>(null) }
    var socialPhotoLikes by remember { mutableStateOf(SocialReactionState(0, false)) }
    var socialStoryLikes by remember { mutableStateOf(SocialReactionState(0, false)) }
    var socialPhotoComments by remember { mutableStateOf(emptyList<SocialPhotoComment>()) }
    var socialCommentDraft by remember { mutableStateOf("") }
    var socialReplyDraft by remember { mutableStateOf("") }
    var socialInteractionBusy by remember { mutableStateOf(false) }

    var loadingProfile by remember { mutableStateOf(false) }
    var createGroupOpen by remember { mutableStateOf(false) }
    var groupTitle by remember { mutableStateOf("") }
    var groupSearch by remember { mutableStateOf("") }
    var groupUsers by remember { mutableStateOf(emptyList<UserItem>()) }
    var selectedGroupUsers by remember { mutableStateOf(emptySet<String>()) }
    var creatingGroup by remember { mutableStateOf(false) }
    var groupManagementOpen by remember { mutableStateOf(false) }
    var groupManagementBusy by remember { mutableStateOf(false) }
    var groupManagerCanEdit by remember { mutableStateOf(false) }
    var groupMembers by remember { mutableStateOf(emptyList<GroupMemberItem>()) }
    var groupNameDraft by remember { mutableStateOf("") }
    var groupSearchDraft by remember { mutableStateOf("") }
    var groupSearchResults by remember { mutableStateOf(emptyList<UserItem>()) }
    var memberToRemove by remember { mutableStateOf<GroupMemberItem?>(null) }
    var replyTarget by remember { mutableStateOf<MessageItem?>(null) }
    var editingTarget by remember { mutableStateOf<MessageItem?>(null) }
    var forwardingTarget by remember { mutableStateOf<MessageItem?>(null) }
    var forwardingBusy by remember { mutableStateOf(false) }
    var forwardingSelectedChatIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var forwardingSearch by remember { mutableStateOf("") }
    var editDraft by remember { mutableStateOf("") }
    var e2eeClient by remember { mutableStateOf<E2eeClient?>(null) }
    var e2eeStatus by remember { mutableStateOf("Шифрование не проверено") }
    var e2eeRecoveryRequired by remember { mutableStateOf(false) }
    var recoveryCodeInput by remember { mutableStateOf("") }
    var backupRecoveryCode by remember { mutableStateOf("") }
    var backupBusy by remember { mutableStateOf(false) }
    var keyRefreshBusy by remember { mutableStateOf(false) }
    var trustCandidate by remember { mutableStateOf<E2eeRemoteDevice?>(null) }
    var trustPeerId by remember { mutableStateOf<String?>(null) }
    var groupTrustQueue by remember { mutableStateOf(emptyList<Pair<String, E2eeRemoteDevice>>()) }
    LaunchedEffect(signedIn, homeTab) {
        if (signedIn && homeTab == "chats") {
            runCatching { api.activeStories() }.onSuccess { socialStories = it }
            runCatching { api.listUsers("", 0, 50) }.onSuccess { page ->
                contactsUsers = page
                contactsOffset = page.size
                contactsHasMore = page.size == 50
            }
        }
    }

    LaunchedEffect(viewedProfile?.id) {
        val profileId = viewedProfile?.id ?: run { viewedProfilePhotos = emptyList(); return@LaunchedEffect }
        try { viewedProfilePhotos = api.profilePhotos(profileId) }
        catch (_: Exception) { viewedProfilePhotos = emptyList() }
    }

    LaunchedEffect(selected?.id, messages) {
        val chatId = selected?.id ?: return@LaunchedEffect
        messages.lastOrNull()?.let { latest ->
            chatPreviews[chatId] = chatMessagePreview(latest, store.userId.orEmpty())
        }
    }

    // Keep the encrypted cloud copy current after messages are decrypted or history pages are loaded.
    // The backup is uploaded only after the user has explicitly enabled it with a recovery code.
    LaunchedEffect(e2eeClient, messages) {
        val client = e2eeClient ?: return@LaunchedEffect
        if (!client.hasRecoveryKey()) return@LaunchedEffect
        delay(1_500L)
        runCatching { api.syncE2eeBackupIfEnabled(client) }
    }

    LaunchedEffect(signedIn, selected?.id) {
        val chatId = selected?.id
        if (chatId == null) {
            currentChatMuted = false
        } else if (signedIn) {
            while (true) {
                currentChatMuted = runCatching { api.isConversationMuted(chatId) }.getOrDefault(false)
                delay(60_000L)
            }
        }
    }

    LaunchedEffect(selected?.id, store.userId) {
        context.getSharedPreferences("nexura_runtime", android.content.Context.MODE_PRIVATE)
            .edit().putString("active_chat_id", selected?.id).apply()
        selected?.id?.let { chatId ->
            val prefs = context.getSharedPreferences("nexura_chat_prefs_${store.userId.orEmpty()}", Context.MODE_PRIVATE)
            chatWallpaperColor = Color(prefs.getInt("wallpaper_$chatId", 0xFF100C1D.toInt()))
            chatWallpaperId = prefs.getString("wallpaper_pattern_$chatId", "midnight") ?: "midnight"
            chatWallpaperImage = prefs.getString("wallpaper_image_$chatId", null)
            chatBubbleColor = Color(prefs.getInt("bubble_$chatId", 0xFF6945C7.toInt()))
        } ?: run {
            chatWallpaperColor = Color(0xFF100C1D)
            chatWallpaperId = "midnight"
            chatWallpaperImage = null
            chatBubbleColor = Color(0xFF6945C7)
        }
    }

    LaunchedEffect(signedIn, selected?.id) {
        val chatId = selected?.id
        if (signedIn && chatId != null) {
            while (true) {
                delay(if (lowDataMode) 60_000L else 15_000L)
                runCatching {
                    val latestReactions = api.messageReactions(chatId)
                    val latestPin = api.pinnedMessage(chatId)
                    if (selected?.id == chatId) {
                        messageReactions = latestReactions
                        pinnedMessageId = latestPin
                    }
                }
            }
        }
    }

    LaunchedEffect(signedIn, selected?.id) {
        peerTyping = false
        val chatId = selected?.id
        if (signedIn && chatId != null) {
            while (true) {
                peerTyping = runCatching { api.isPeerTyping(chatId) }.getOrDefault(false)
                delay(if (lowDataMode) 8_000L else 2_500L)
            }
        }
    }
    LaunchedEffect(signedIn, selected?.id, draft) {
        val chatId = selected?.id ?: return@LaunchedEffect
        if (!signedIn) return@LaunchedEffect
        if (draft.isBlank()) runCatching { api.setTypingStatus(chatId, false) }
        else {
            delay(650L)
            runCatching { api.setTypingStatus(chatId, true) }
        }
    }

    // Refresh the peer's privacy-aware presence while a direct chat is open.
    // The server returns only the fields permitted by that user's privacy settings.
    LaunchedEffect(signedIn, selected?.id, selected?.peerUserId) {
        chatPresence = null
        val peerId = selected?.takeIf { it.kind == "direct" }?.peerUserId
        if (signedIn && !peerId.isNullOrBlank()) {
            while (true) {
                runCatching { api.userPresence(peerId) }
                    .onSuccess { presence ->
                        if (selected?.peerUserId == peerId) chatPresence = presence
                    }
                delay(30_000L)
            }
        }
    }

    fun syncContacts() {
        scope.launch {
            syncingContacts = true
            contactsError = ""
            try {
                val rawContacts = withContext(Dispatchers.IO) {
                    val found = linkedMapOf<String, String>()
                    val country = Locale.getDefault().country.ifBlank { "US" }
                    val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER)
                    context.contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, projection, null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC")?.use { cursor ->
                        val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        while (cursor.moveToNext() && found.size < 500) {
                            val name = if (nameIndex >= 0) cursor.getString(nameIndex).orEmpty() else ""
                            val rawNumber = if (numberIndex >= 0) cursor.getString(numberIndex).orEmpty() else ""
                            val normalized = try { PhoneNumberUtils.formatNumberToE164(rawNumber, country) } catch (_: Exception) { null }
                            val phone = normalized ?: rawNumber.filterIndexed { index, ch -> ch.isDigit() || (ch == '+' && index == 0) }
                            if (phone.matches(Regex("^\\+[1-9][0-9]{7,14}$"))) found.putIfAbsent(phone, name.ifBlank { phone })
                        }
                    }
                    found.map { DeviceContact(it.value, it.key) }
                }
                val matches = api.matchContacts(rawContacts.map { it.phone })
                val byPhone = matches.associateBy { it.phone }
                deviceContacts = rawContacts.map { it.copy(match = byPhone[it.phone]) }
                contactsSynced = true
                if (deviceContacts.isEmpty()) contactsError = "В адресной книге не найдено номеров в международном формате."
            } catch (e: Exception) { contactsError = e.message ?: "Не удалось синхронизировать контакты" }
            finally { syncingContacts = false }
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) syncContacts() else contactsError = "Разрешите доступ к контактам, чтобы найти знакомых в Nexura."
    }

    fun inviteContact(contact: DeviceContact) {
        val shareText = "Привет, ${contact.name}! Давай общаться в Nexura Messenger. Найди Nexura в Google Play: https://play.google.com/store/apps/details?id=com.nexura.messenger"
        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }
        context.startActivity(Intent.createChooser(send, "Пригласить в Nexura"))
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            try {
                val file = File.createTempFile("nexura-voice-", ".m4a", context.cacheDir)
                val recorder = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
                recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                recorder.setAudioEncodingBitRate(96_000)
                recorder.setAudioSamplingRate(44_100)
                recorder.setOutputFile(file.absolutePath)
                recorder.prepare()
                recorder.start()
                voiceFile = file
                voiceRecorder = recorder
                recordingVoice = true
                notice = "Идёт запись голосового сообщения"
            } catch (e: Exception) {
                voiceRecorder?.let { runCatching { it.stop(); it.release() } }
                voiceRecorder = null
                voiceFile?.delete()
                voiceFile = null
                error = e.message ?: "Не удалось начать запись"
            }
        } else error = "Разрешите доступ к микрофону для записи голосовых сообщений"
    }

    fun sendPickedMedia(uri: Uri?) {
        if (uri == null) return
        runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        pendingMediaUri = uri
    }

    fun sendPendingMedia(chat: ChatItem, uri: Uri, caption: String, replyToId: String?) {
        if (sendingImage) return
        sendingImage = true
        val messageId = UUID.randomUUID().toString()
        val createdAt = java.time.Instant.now().toString()
        val mimeType = context.contentResolver.getType(uri)
            ?: if (uri.scheme == "file" && uri.path?.endsWith(".m4a", true) == true) "audio/mp4" else "application/octet-stream"
        val mediaKind = when {
            mimeType.startsWith("image/") -> "image"
            mimeType.startsWith("video/") -> "video"
            mimeType.startsWith("audio/") -> "audio"
            else -> "file"
        }
        val displayName = runCatching {
            context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment?.substringAfterLast('/') ?: when(mediaKind) {
            "audio" -> "Голосовое сообщение"
            "image" -> "Фото"
            "video" -> "Видео"
            else -> "Файл"
        }
        val optimistic = MessageItem(
            messageId, store.userId.orEmpty(), uri.toString(), createdAt,
            "media", replyToId, encrypted = true, securityWarning = false,
            mediaKind = mediaKind, mediaCaption = caption, mediaFileName = displayName, mediaMimeType = mimeType
        )
        messages = (messages + optimistic).distinctBy { it.id }.sortedBy { it.createdAt }
        val optimisticSnapshot = messages.toList()
        scope.launch(Dispatchers.IO) { runCatching { localCache.saveMessages(store.userId.orEmpty(), chat.id, optimisticSnapshot) } }
        messageDelivery[messageId] = "sending"
        failedMediaRetries.remove(messageId)
        draft = ""
        chatDrafts[chat.id] = ""
        replyTarget = null
        pendingMediaUri = null
        scope.launch {
            error = ""
            var encrypted: EncryptedMediaFile? = null
            var uploaded = false
            try {
                val client = e2eeClient ?: throw IllegalStateException("Ключ E2EE ещё не готов")
                encrypted = withContext(Dispatchers.IO) {
                    E2eeMediaCrypto.encryptUri(context.contentResolver, uri, context.cacheDir)
                }
                // Upload media independently; serialize only the final E2EE envelope
                // with text sends so simultaneous Olm ratchet operations cannot race.
                if (chat.kind == "direct") {
                    api.sendEncryptedMediaMessage(chat.id, client, encrypted!!, caption, replyToId, messageId, messageSendMutex)
                } else {
                    api.sendEncryptedGroupMediaMessage(chat.id, client, encrypted!!, caption, replyToId, messageId, messageSendMutex)
                }
                uploaded = true
                messageDelivery[messageId] = "sent"
                failedMediaRetries.remove(messageId)
                if (selected?.id == chat.id) {
                    runCatching {
                        messages = api.messages(chat.id, e2eeClient)
                        withContext(Dispatchers.IO) { localCache.saveMessages(store.userId.orEmpty(), chat.id, messages) }
                    }
                }
                notice = "Медиа отправлено"
            } catch (e: Exception) {
                encrypted?.file?.delete()
                messageDelivery[messageId] = "failed"
                failedMediaRetries[messageId] = Triple(chat, uri, caption to replyToId)
                error = e.message ?: "Не удалось отправить медиа"
            } finally {
                if (uploaded && uri.scheme == "file") uri.path?.let(::File)?.delete()
                sendingImage = false
            }
        }
    }

    fun stopVoiceRecording(chat: ChatItem) {
        val recorder = voiceRecorder ?: return
        val file = voiceFile
        try {
            recorder.stop()
            recorder.release()
            voiceRecorder = null
            recordingVoice = false
            if (file == null || !file.exists() || file.length() < 100) {
                file?.delete()
                voiceFile = null
                error = "Запись слишком короткая"
            } else {
                sendPendingMedia(chat, Uri.fromFile(file), "", null)
                voiceFile = null
            }
        } catch (e: Exception) {
            runCatching { recorder.reset(); recorder.release() }
            voiceRecorder = null
            recordingVoice = false
            file?.delete()
            voiceFile = null
            error = "Не удалось завершить запись. Попробуйте ещё раз."
        }
    }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        sendPickedMedia(uri)
    }
    val downloadMediaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { destination ->
        val source = pendingDownloadFile
        pendingDownloadFile = null
        if (destination != null && source != null && source.exists()) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(destination)?.use { output ->
                        source.inputStream().use { input -> input.copyTo(output) }
                    } ?: throw IOException("Не удалось открыть файл для сохранения")
                }.onSuccess {
                    withContext(Dispatchers.Main) { notice = "Файл сохранён в выбранную папку" }
                }.onFailure {
                    withContext(Dispatchers.Main) { error = it.message ?: "Не удалось сохранить файл" }
                }
            }
        }
    }

    val storyPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            socialBusy = true
            try {
                val bytes = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: throw IOException("Не удалось прочитать файл") }
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                api.publishStory(bytes, mime, socialCaption)
                socialCaption = ""
                socialStories = api.activeStories()
                notice = "История опубликована на 24 часа"
            } catch (e: Exception) { error = e.message ?: "Не удалось опубликовать историю" }
            finally { socialBusy = false }
        }
    }
    val profilePhotoPublisher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            socialBusy = true
            try {
                val bytes = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: throw IOException("Не удалось прочитать фотографию") }
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                api.publishProfilePhoto(bytes, mime, socialCaption)
                socialCaption = ""
                socialPhotos = api.profilePhotos(store.userId.orEmpty())
                notice = "Фотография добавлена в профиль"
            } catch (e: Exception) { error = e.message ?: "Не удалось добавить фотографию" }
            finally { socialBusy = false }
        }
    }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        profilePhotoUri = uri
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> bannerPhotoUri = uri }
    val chatWallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            chatWallpaperImage = uri.toString()
            chatWallpaperId = "custom"
            selected?.id?.let { id ->
                context.getSharedPreferences("nexura_chat_prefs_${store.userId.orEmpty()}", Context.MODE_PRIVATE)
                    .edit().putString("wallpaper_image_$id", uri.toString()).putString("wallpaper_pattern_$id", "custom").apply()
            }
        }
    }

    val visibleChats = chats
        .filter { it.title.contains(chatFilter, ignoreCase = true) }
        .filter { if (chatListFilter == "archive") it.archivedAt != null else it.archivedAt == null }
        .filter {
            when (chatListFilter) {
                "unread" -> it.unreadCount > 0
                "favorites" -> favoriteChatIds.contains(it.id)
                else -> true
            }
        }
        .sortedWith(
            compareByDescending<ChatItem> { it.title == "⭐ Избранное" }
                .thenByDescending { it.pinnedAt != null }
                .thenByDescending { it.pinnedAt.orEmpty() }
                .thenByDescending { favoriteChatIds.contains(it.id) }
                .thenBy {
                    when (chatSortMode) {
                        "name" -> it.title.lowercase()
                        "unread" -> (999999 - it.unreadCount).toString().padStart(6, '0')
                        else -> ""
                    }
                }
                .thenByDescending { if (chatSortMode == "date") it.updated.orEmpty() else "" }
                .thenByDescending { if (chatSortMode == "unread") it.unreadCount else 0 }
        )

    fun loadChats(refresh: Boolean = false) {
        scope.launch {
            if (refresh) refreshingChats = true
            busy = true
            try {
                val latestChats = api.chats()
                val savedChatId = api.getOrCreateSavedConversation()
                val withSavedChat = if (latestChats.any { it.id == savedChatId }) latestChats else {
                    latestChats + ChatItem(savedChatId, "⭐ Избранное", "group", null, avatar = "⭐", chatMode = "cloud")
                }
                chats = withSavedChat
                // ChatItem intentionally contains no server-side plaintext preview: message bodies are E2EE.
                // Seed each row from this account's encrypted-at-rest local message cache.
                val cachedPreviews = withContext(Dispatchers.IO) {
                    withSavedChat.mapNotNull { chat ->
                        localCache.readMessages(store.userId.orEmpty(), chat.id)
                            .maxWithOrNull(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                            ?.let { chat.id to chatMessagePreview(it, store.userId.orEmpty()) }
                    }
                }
                chatPreviews.clear()
                cachedPreviews.forEach { (chatId, preview) -> chatPreviews[chatId] = preview }
                withContext(Dispatchers.IO) { localCache.saveChats(store.userId.orEmpty(), withSavedChat) }
                error = ""
            } catch (e: Exception) {
                error = e.message ?: "Не удалось загрузить чаты"
            } finally {
                busy = false
                refreshingChats = false
            }
        }
    }

    fun dispatchSecureMessage(
        chat: ChatItem, messageId: String, text: String, replyToId: String?, createdAt: String? = null
    ) {
        if (messageDelivery[messageId] == "sending" || messageDelivery[messageId] == "sent") return
        // A legacy cached chat has no authoritative mode until its metadata request finishes.
        // Never route a secret outbox item through the cloud sender by guessing.
        if (chat.chatMode != "cloud" && chat.chatMode != "secret") {
            messageDelivery[messageId] = "pending"
            failedMessageRetries.remove(messageId)
            return
        }
        messageDelivery[messageId] = "sending"
        failedMessageRetries.remove(messageId)
        scope.launch {
            try {
                val secureClient = if (chat.chatMode == "secret") {
                    e2eeClient ?: throw IllegalStateException("Локальный ключ E2EE ещё не готов")
                } else null
                // Secret chats keep the durable local E2EE outbox. Cloud chats use
                // the server-managed AES-GCM archive and do not advance an Olm ratchet.
                if (chat.chatMode == "secret") {
                    withContext(Dispatchers.IO) {
                        secureClient!!.savePendingOutgoing(chat.id, messageId, text, replyToId, createdAt)
                    }
                } else if (lowDataMode) {
                    withContext(Dispatchers.IO) {
                        store.savePendingCloudMessage(messageId, chat.id, text, replyToId)
                    }
                }
                var delivered = false
                var lastFailure: Exception? = null
                for (attempt in 0..2) {
                    try {
                        messageSendMutex.withLock {
                            // Olm/JNI encryption is CPU work; never run it on Compose's main thread.
                            withContext(Dispatchers.Default) {
                                if (chat.chatMode == "cloud") {
                                    api.sendCloudMessage(chat.id, messageId, text, replyToId)
                                } else if (chat.kind == "direct") {
                                    api.sendEncryptedDirectMessage(chat.id, secureClient!!, messageId, text, replyToId)
                                } else {
                                    api.sendEncryptedGroupMessage(chat.id, secureClient!!, messageId, text, replyToId = replyToId)
                                }
                            }
                        }
                        delivered = true
                        break
                    } catch (e: Exception) {
                        lastFailure = e
                        // Do not waste retries on permanent HTTP/client errors. A transient
                        // network failure keeps the same durable outbox item and message ID.
                        if (e !is E2eePreKeyUnavailableException && !isRetryableOutboxFailure(e)) throw e
                        if (attempt < 2) delay(if (attempt == 0) 1_500L else 4_000L)
                    }
                }
                if (delivered) {
                    messageDelivery[messageId] = "sent"
                    failedMessageRetries.remove(messageId)
                    if (chat.chatMode == "cloud") {
                        withContext(Dispatchers.IO) { store.removePendingCloudMessage(messageId) }
                    }
                    // Only secret chats advance Olm ratchets and need E2EE backup sync.
                    if (chat.chatMode == "secret") {
                        runCatching { api.syncE2eeBackupIfEnabled(secureClient!!) }
                    }
                } else {
                    throw lastFailure ?: IOException("Не удалось отправить защищённое сообщение")
                }
            } catch (e: Exception) {
                if (e is E2eePreKeyUnavailableException || isRetryableOutboxFailure(e)) {
                    // Offline/temporary server failures are queued, not shown as a permanent
                    // send error. The encrypted-at-rest outbox retries with the same UUID.
                    messageDelivery[messageId] = "pending"
                    failedMessageRetries.remove(messageId)
                } else {
                    messageDelivery[messageId] = "failed"
                    failedMessageRetries[messageId] = Triple(chat, text, replyToId)
                    error = e.message ?: "Не удалось отправить защищённое сообщение"
                }
            }
        }
    }


    fun openChat(chat: ChatItem, jumpToMessageId: String? = null) {
        selected?.let { previous -> chatDrafts[previous.id] = draft }
        selected = chat
        peerReadReceiptAt = null
        draft = chatDrafts[chat.id].orEmpty()
        messages = emptyList()
        lastSyncedMessageTimestamp = null
        lastSyncedMessageId = null
        hasMoreMessages = false
        loadingOlderMessages = false
        messageReactions = emptyMap()
        pinnedMessageId = null
        canManagePins = false
        scrollToMessageId = null
        replyTarget = null
        chatSearchOpen = false
        chatSearchQuery = ""
        scope.launch {
            try {
                // Show the encrypted local snapshot immediately, without waiting for network.
                val cachedMessages = withContext(Dispatchers.IO) {
                    localCache.readMessages(store.userId.orEmpty(), chat.id)
                }
                if (selected?.id != chat.id) return@launch
                if (cachedMessages.isNotEmpty()) {
                    messages = cachedMessages
                    hasMoreMessages = true
                    val cachedNewest = cachedMessages.maxWithOrNull(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                    lastSyncedMessageTimestamp = cachedNewest?.createdAt
                    lastSyncedMessageId = cachedNewest?.id
                }

                // Older cache versions did not persist chat_mode. Resolve those entries
                // from the server before deciding whether a send needs E2EE.
                var activeChat = chat
                if (activeChat.chatMode == "unknown") {
                    val resolvedMode = withContext(Dispatchers.IO) {
                        api.conversationChatMode(activeChat.id)
                    }
                    activeChat = activeChat.copy(chatMode = resolvedMode)
                    if (selected?.id == activeChat.id) {
                        selected = activeChat
                        val updatedChats = chats.map { if (it.id == activeChat.id) activeChat else it }
                        chats = updatedChats
                        withContext(Dispatchers.IO) {
                            localCache.saveChats(store.userId.orEmpty(), updatedChats)
                        }
                    }
                }

                // Start with a smaller first network page on low-memory phones.
                val loadedMessages = withContext(Dispatchers.IO) {
                    api.messages(activeChat.id, e2eeClient, pageSize = 20)
                }
                val jumpMessages = if (!jumpToMessageId.isNullOrBlank()) withContext(Dispatchers.IO) {
                    val target = api.messages(activeChat.id, e2eeClient, targetMessageId = jumpToMessageId).firstOrNull()
                    if (target == null) emptyList() else {
                        val before = api.messages(activeChat.id, e2eeClient, beforeCreatedAt = target.createdAt, pageSize = 30)
                        val after = api.messages(activeChat.id, e2eeClient, afterCreatedAt = target.createdAt, pageSize = 30)
                        (before + after + target).distinctBy { it.id }
                    }
                } else emptyList()
                val pendingForChat = withContext(Dispatchers.IO) {
                    e2eeClient?.pendingOutgoingMessages().orEmpty().filter { it.conversationId == activeChat.id }
                }
                if (selected?.id != chat.id) return@launch

                val pendingItems = pendingForChat.map { pending ->
                    MessageItem(
                        pending.messageId, store.userId.orEmpty(), pending.plaintext, pending.createdAt,
                        "text", pending.replyToId, encrypted = true, securityWarning = false
                    )
                }
                // Prefer freshly decrypted server rows, while retaining older cached pages.
                messages = (loadedMessages + cachedMessages + pendingItems + jumpMessages).distinctBy { it.id }
                    .sortedWith(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                if (jumpMessages.isNotEmpty()) scrollToMessageId = jumpToMessageId
                withContext(Dispatchers.IO) {
                    localCache.saveMessages(store.userId.orEmpty(), chat.id, messages)
                }
                hasMoreMessages = loadedMessages.size >= 20 || cachedMessages.isNotEmpty()
                val newest = loadedMessages.maxWithOrNull(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                lastSyncedMessageTimestamp = newest?.createdAt ?: "1970-01-01T00:00:00Z"
                lastSyncedMessageId = newest?.id

                pendingForChat.forEach { pending ->
                    dispatchSecureMessage(activeChat, pending.messageId, pending.plaintext, pending.replyToId, pending.createdAt)
                }

                // These metadata requests are independent. Run them together after
                // the messages are already visible so they cannot delay chat opening.
                val metadata = kotlinx.coroutines.coroutineScope {
                    val reactionsJob = async { runCatching { api.messageReactions(chat.id) }.getOrDefault(emptyMap()) }
                    val pinnedJob = async { runCatching { api.pinnedMessage(chat.id) }.getOrNull() }
                    val manageJob = async { runCatching { api.canPinMessages(chat.id) }.getOrDefault(false) }
                    val receiptJob = async {
                        runCatching { api.peerReadReceiptAt(chat.id, chat.peerUserId) }.getOrNull()
                    }
                    val readJob = async { runCatching { api.markChatRead(chat.id, readReceiptsEnabled) } }
                    val result = listOf(
                        reactionsJob.await(), pinnedJob.await(), manageJob.await(), receiptJob.await()
                    )
                    readJob.await()
                    result
                }
                @Suppress("UNCHECKED_CAST")
                val reactions = metadata[0] as Map<String, List<MessageReaction>>
                val pinned = metadata[1] as String?
                val manage = metadata[2] as Boolean
                val receipt = metadata[3] as String?
                if (selected?.id == chat.id) {
                    messageReactions = reactions
                    pinnedMessageId = pinned
                    canManagePins = manage
                    peerReadReceiptAt = receipt
                    chats = chats.map { if (it.id == chat.id) it.copy(unreadCount = 0) else it }
                }
            } catch (e: Exception) {
                if (selected?.id == chat.id) error = e.message ?: "Не удалось загрузить сообщения"
            }
        }
    }


    fun scheduleDraft(chat: ChatItem) {
        val text = draft.trim()
        if (text.isBlank()) { notice = "Сначала напишите текст сообщения"; return }
        val now = Calendar.getInstance()
        DatePickerDialog(context, { _, year, month, day ->
            val chosen = Calendar.getInstance().apply {
                set(Calendar.YEAR, year); set(Calendar.MONTH, month); set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            TimePickerDialog(context, { _, hour, minute ->
                chosen.set(Calendar.HOUR_OF_DAY, hour); chosen.set(Calendar.MINUTE, minute)
                if (chosen.timeInMillis <= System.currentTimeMillis() + 10_000L) {
                    error = "Выберите время хотя бы на 10 секунд позже"
                } else {
                    val scheduled = SessionStore.ScheduledText(
                        UUID.randomUUID().toString(), chat.id, text, replyTarget?.id, chosen.timeInMillis
                    )
                    store.saveScheduledText(scheduled)
                    val request = OneTimeWorkRequestBuilder<ScheduledMessageWorker>()
                        .setInputData(workDataOf(ScheduledMessageWorker.KEY_SCHEDULED_ID to scheduled.id))
                        .setInitialDelay((scheduled.sendAtMillis - System.currentTimeMillis()).coerceAtLeast(0L), TimeUnit.MILLISECONDS)
                        .build()
                    WorkManager.getInstance(context).enqueueUniqueWork(
                        "nexura-scheduled-${scheduled.id}", ExistingWorkPolicy.KEEP, request
                    )
                    draft = ""; chatDrafts[chat.id] = ""; replyTarget = null
                    notice = "Сообщение запланировано на " + java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(chosen.time)
                }
            }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), android.text.format.DateFormat.is24HourFormat(context)).show()
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.minDate = System.currentTimeMillis()
        }.show()
    }

    fun sendSecureMessage(chat: ChatItem, text: String, replyToId: String?) {
        if (text.isBlank()) return
        if (chat.chatMode != "cloud" && chat.chatMode != "secret") {
            error = "Подключаем чат. Подожди пару секунд и отправь сообщение ещё раз."
            return
        }
        val messageId = UUID.randomUUID().toString()
        draft = ""
        chatDrafts[chat.id] = ""
        replyTarget = null
        val createdAt = java.time.Instant.now().toString()
        val optimistic = MessageItem(
            messageId, store.userId.orEmpty(), text, createdAt,
            "text", replyToId, encrypted = true, securityWarning = false
        )
        messages = (messages + optimistic).distinctBy { it.id }.sortedBy { it.createdAt }
        scope.launch(Dispatchers.IO) {
            localCache.saveMessages(store.userId.orEmpty(), chat.id, messages)
        }
        dispatchSecureMessage(chat, messageId, text, replyToId, createdAt)
    }

    LaunchedEffect(authCallback) {
        if (authCallback?.scheme == "nexura" && authCallback.host == "auth" && authCallback.path == "/callback") {
            busy = true
            error = ""
            try {
                api.consumeAuthCallback(authCallback)
                usernameSetupRequired = false
                signedIn = !store.accessToken.isNullOrBlank()
                notice = "Добро пожаловать в Nexura!"
            } catch (e: Exception) {
                error = e.message ?: "Не удалось завершить вход"
            } finally { busy = false }
        }
    }

    LaunchedEffect(authCallback, signedIn, chats) {
        val targetChatId = if (authCallback?.scheme == "nexura" && authCallback.host == "chat") {
            authCallback.pathSegments.firstOrNull()?.takeIf { raw ->
                raw.matches(Regex("(?i)^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"))
            }?.let { raw -> runCatching { UUID.fromString(raw).toString() }.getOrNull() }
        } else null
        if (signedIn && targetChatId != null) {
            val targetChat = chats.firstOrNull { it.id.equals(targetChatId, ignoreCase = true) }
            if (targetChat != null && selected?.id != targetChat.id) {
                openChat(targetChat)
            }
        }
    }

    LaunchedEffect(signedIn, usernameSetupRequired, homeTab, contactsSearch) {
        if (signedIn && homeTab == "contacts" && !usernameSetupRequired) {
            delay(250L)
            contactsLoading = true
            try {
                val page = api.listUsers(contactsSearch, 0, 50)
                contactsUsers = page
                contactsOffset = page.size
                contactsHasMore = page.size == 50
            } catch (e: Exception) {
                error = e.message ?: "Не удалось загрузить пользователей"
            } finally { contactsLoading = false }
        }
    }

    // Private social media URLs are time-limited. Re-sign them whenever the
    // social screen is opened or the user switches between active stories/archive.
    LaunchedEffect(signedIn, homeTab, socialArchiveOpen) {
        if (signedIn && homeTab == "social") {
            socialBusy = true
            try {
                if (socialArchiveOpen) socialArchive = api.myStoryArchive()
                else socialStories = api.activeStories()
                socialPhotos = api.profilePhotos(store.userId.orEmpty())
            } catch (e: Exception) {
                error = e.message ?: "Не удалось обновить фотографии и истории"
            } finally {
                socialBusy = false
            }
        }
    }

    LaunchedEffect(signedIn) {
        if (signedIn) {
            launch {
                while (true) {
                    if (context.getSharedPreferences("nexura_runtime", Context.MODE_PRIVATE).getBoolean("activity_visible", false)) runCatching { api.updatePresenceHeartbeat() }
                    delay(if (lowDataMode) 180_000L else 60_000L)
                }
            }
            try {
                // Load the last known conversation list before waiting for Supabase.
                val cachedChats = withContext(Dispatchers.IO) {
                    localCache.readChats(store.userId.orEmpty())
                }
                if (cachedChats.isNotEmpty()) {
                    chats = cachedChats
                    val cachedPreviews = withContext(Dispatchers.IO) {
                        cachedChats.mapNotNull { cachedChat ->
                            localCache.readMessages(store.userId.orEmpty(), cachedChat.id)
                                .lastOrNull()?.let { cachedChat.id to chatMessagePreview(it, store.userId.orEmpty()) }
                        }
                    }
                    chatPreviews.clear()
                    cachedPreviews.forEach { (chatId, preview) -> chatPreviews[chatId] = preview }
                }
                api.restoreSession()
                // Build the local E2EE client immediately after session restoration.
                // This local-only step must not wait for profile/privacy/chat-list requests:
                // a fast tap on a cached secret chat must not race device initialization.
                val e2eeUserId = store.userId
                val localE2eeClient = if (!e2eeUserId.isNullOrBlank()) {
                    runCatching { E2eeClient(context.applicationContext, e2eeUserId) }
                        .onFailure { e2eeStatus = "Не удалось подготовить E2EE: ${it.message ?: "ошибка устройства"}" }
                        .getOrNull()
                } else null
                if (localE2eeClient != null) e2eeClient = localE2eeClient

                val ownProfile = api.myProfile() // Create a profile row for accounts that have not opened settings yet.
                profileName = ownProfile.displayName
                profileEmail = runCatching { api.currentUserEmail() }.getOrDefault("")
                profileUsername = ownProfile.username
                usernameDraft = ownProfile.username
                usernameSetupRequired = ownProfile.username.isBlank()
                val initialPrivacy = api.privacySettings()
                showOnlineStatus = initialPrivacy.showOnlineStatus
                readReceiptsEnabled = initialPrivacy.readReceiptsEnabled
                notificationPrefs = try { api.notificationPreferences() } catch (_: Exception) { NotificationPreferences() }
                context.getSharedPreferences("nexura_notification_settings", Context.MODE_PRIVATE).edit()
                    .putBoolean("sound_enabled", notificationPrefs.soundEnabled)
                    .putBoolean("vibration_enabled", notificationPrefs.vibrationEnabled)
                    .apply()
                val latestChats = api.chats()
                chats = latestChats
                withContext(Dispatchers.IO) { localCache.saveChats(store.userId.orEmpty(), latestChats) }
                if (localE2eeClient != null) {
                    val hadLocalDevice = localE2eeClient.hasLocalDevice()
                    val previousServerDevice = !hadLocalDevice && api.hasRegisteredE2eeDevice()
                    // Cloud-history messages are restored independently of the legacy Olm
                    // device backup. A new install must not be blocked by a recovery code.
                    e2eeRecoveryRequired = false
                    try {
                        val available = api.publishE2eeDevice(localE2eeClient)
                        e2eeStatus = if (!hadLocalDevice && previousServerDevice) {
                            "Новое устройство зарегистрировано · облачная история доступна"
                        } else "Устройство зарегистрировано · $available ключей"
                        runCatching { api.syncE2eeBackupIfEnabled(localE2eeClient) }
                    } catch (e: Exception) {
                        e2eeStatus = "Каталог ключей недоступен: ${e.message ?: "ожидается настройка сервера"}"
                    }
                }
                val outgoingClient = e2eeClient
                if (outgoingClient != null) {
                    // A fresh install has no local message cache. Fetch one newest message per
                    // recent chat through the normal E2EE decrypt path so the list can show real
                    // previews without ever requesting or storing server-side plaintext.
                    launch {
                        latestChats.take(50).chunked(4).forEach { batch ->
                            val previewRows = coroutineScope {
                                batch.map { chat ->
                                    async(Dispatchers.IO) {
                                        runCatching {
                                            val newest = api.messages(chat.id, outgoingClient, pageSize = 1).lastOrNull()
                                            if (newest != null && !newest.content.startsWith("🔒") &&
                                                !newest.content.startsWith("⚠")) {
                                                val existing = localCache.readMessages(store.userId.orEmpty(), chat.id)
                                                localCache.saveMessages(
                                                    store.userId.orEmpty(), chat.id,
                                                    (existing + newest).distinctBy { it.id }
                                                )
                                                chat.id to chatMessagePreview(newest, store.userId.orEmpty())
                                            } else null
                                        }.getOrNull()
                                    }
                                }.mapNotNull { it.await() }
                            }
                            previewRows.forEach { (chatId, preview) -> chatPreviews[chatId] = preview }
                        }
                    }
                    val pendingOutgoing = withContext(Dispatchers.IO) {
                        outgoingClient.pendingOutgoingMessages()
                    }
                    pendingOutgoing.forEach { pending ->
                        val targetChat = chats.firstOrNull { it.id == pending.conversationId }
                        if (targetChat != null) {
                            dispatchSecureMessage(
                                targetChat, pending.messageId, pending.plaintext,
                                pending.replyToId, pending.createdAt
                            )
                        }
                    }
                }
                // Persistently retry FCM token registration when network/auth becomes available.
                com.nexura.messenger.push.PushTokenSyncWorker.enqueue(context)
            } catch (e: Exception) {
                error = e.message ?: "Не удалось восстановить сессию"
                if (store.accessToken.isNullOrBlank() && store.refreshToken.isNullOrBlank()) signedIn = false
            }

            // Keep the recipient's public one-time-key pool replenished automatically.
            // This runs while Nexura is active, so people never need to open key settings.
            launch {
                delay(30_000L)
                var retryDelay = 30_000L
                while (true) {
                    val client = e2eeClient
                    if (client == null || e2eeRecoveryRequired) {
                        delay(60_000L)
                        continue
                    }
                    try {
                        val available = withContext(Dispatchers.IO) {
                            api.publishE2eeDevice(client)
                        }
                        e2eeStatus = "Защита обновлена · $available ключей"
                        retryDelay = 120_000L
                        delay(if (lowDataMode) 600_000L else 120_000L)
                    } catch (e: Exception) {
                        // Keep the failure visible so users know why key replenishment failed.
                        e2eeStatus = "Не удалось обновить ключи: ${e.message ?: "ошибка сети или сервера"}"
                        delay(retryDelay)
                        retryDelay = (retryDelay * 2).coerceAtMost(300_000L)
                    }
                }
            }
        }
    }

    // Durable outbox recovery: retry queued encrypted messages while the app is active.
    // The queue is stored locally under Android Keystore; the server receives ciphertext only.
    // A bounded backoff avoids hammering Supabase when connectivity or a recipient key is unavailable.
    LaunchedEffect(signedIn) {
        if (signedIn) {
            var retryDelay = 30_000L
            while (true) {
                delay(retryDelay)
                val client = e2eeClient
                if (client == null || e2eeRecoveryRequired) {
                    retryDelay = (retryDelay * 2).coerceAtMost(300_000L)
                    continue
                }
                try {
                    val pending = withContext(Dispatchers.IO) {
                        client.pendingOutgoingMessages()
                    }
                    if (pending.isEmpty()) {
                        retryDelay = 30_000L
                        continue
                    }
                    // Refresh chat metadata so queued messages can resume even if the
                    // conversation list was stale when the device came back online.
                    val latestChats = api.chats()
                    chats = latestChats
                    var resumed = 0
                    pending.forEach { item ->
                        val target = latestChats.firstOrNull { it.id == item.conversationId } ?: return@forEach
                        val state = messageDelivery[item.messageId]
                        if (state != "sending" && state != "sent") {
                            dispatchSecureMessage(
                                target, item.messageId, item.plaintext, item.replyToId, item.createdAt
                            )
                            resumed++
                        }
                    }
                    retryDelay = if (resumed > 0) 30_000L else (retryDelay * 2).coerceAtMost(300_000L)
                } catch (_: Exception) {
                    retryDelay = (retryDelay * 2).coerceAtMost(300_000L)
                }
            }
        }
    }

    // One authenticated Realtime socket watches the user's recent conversations.
    // Incoming events are sync hints; ciphertext is fetched and decrypted through the existing E2EE path.
    LaunchedEffect(signedIn, chats.map { it.id }.take(50)) {
        realtimeConnected = false
        val watchedIds = chats.map { it.id }.take(50)
        if (signedIn && watchedIds.isNotEmpty()) {
            realtimeClient.observeConversations(watchedIds).collect { event ->
                realtimeConnected = event.connected
                val changedChatId = event.changedConversationId
                if (event.connected && event.messageChanged && changedChatId != null) {
                    val changedChat = chats.firstOrNull { it.id == changedChatId }
                    if (changedChat?.chatMode == "cloud" || e2eeClient != null) {
                    runCatching {
                        val cached = withContext(Dispatchers.IO) {
                            localCache.readMessages(store.userId.orEmpty(), changedChatId)
                        }
                        val newestCached = cached.maxWithOrNull(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                        val latest = if (newestCached == null) {
                            api.messages(changedChatId, e2eeClient, pageSize = 20)
                        } else {
                            api.messages(
                                changedChatId, e2eeClient, newestCached.createdAt,
                                afterMessageId = newestCached.id
                            )
                        }
                        if (latest.isNotEmpty()) {
                            val newest = latest.maxWithOrNull(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                            // Keep the chat-list row in sync even when the changed conversation is not open.
                            // Only decrypted plaintext returned by the existing E2EE path is eligible.
                            if (newest != null && !newest.content.startsWith("🔒") && !newest.content.startsWith("⚠")) {
                                chatPreviews[changedChatId] = chatMessagePreview(newest, store.userId.orEmpty())
                            }
                            val base = if (selected?.id == changedChatId) messages else cached
                            val merged = (base + latest).distinctBy { it.id }
                                .sortedWith(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                            withContext(Dispatchers.IO) {
                                localCache.saveMessages(store.userId.orEmpty(), changedChatId, merged)
                            }
                            if (selected?.id == changedChatId) {
                                messages = merged
                                val newest = latest.maxWithOrNull(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                                if (newest != null) {
                                    val timestamp = lastSyncedMessageTimestamp
                                    val id = lastSyncedMessageId
                                    if (timestamp == null || newest.createdAt > timestamp ||
                                        (newest.createdAt == timestamp && newest.id > id.orEmpty())) {
                                        lastSyncedMessageTimestamp = newest.createdAt
                                        lastSyncedMessageId = newest.id
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    // Retry cloud-mode text messages from the encrypted local queue after connectivity returns.
    // The same UUID is reused, so a timeout after server acceptance cannot create duplicates.
    LaunchedEffect(signedIn, chats, lowDataMode) {
        if (signedIn) {
            while (true) {
                delay(if (lowDataMode) 30_000L else 12_000L)
                val queued = withContext(Dispatchers.IO) { store.pendingCloudMessages() }
                queued.forEach { item ->
                    val target = chats.firstOrNull { it.id == item.chatId && it.chatMode == "cloud" }
                    if (target != null && messageDelivery[item.id] != "sending" && messageDelivery[item.id] != "sent") {
                        dispatchSecureMessage(target, item.id, item.text, item.replyToId)
                    }
                }
            }
        }
    }

    // Keep messages and the chat list responsive; optimize the work, not refresh frequency.
    LaunchedEffect(signedIn, selected?.id) {
        if (signedIn) {
            var retryDelay = 2_500L
            var lastReceiptRefresh = 0L
            while (true) {
                val currentChat = selected
                delay(if (lowDataMode) {
                    if (currentChat != null) 60_000L else 180_000L
                } else if (currentChat != null && realtimeConnected) 20_000L else if (currentChat != null) retryDelay else maxOf(20_000L, retryDelay))
                try {
                    if (currentChat != null) {
                        val lastTimestamp = lastSyncedMessageTimestamp
                        val latest = api.messages(currentChat.id, e2eeClient, lastTimestamp, afterMessageId = lastSyncedMessageId)
                        if (currentChat.kind == "direct" && System.currentTimeMillis() - lastReceiptRefresh >= 15_000L) {
                            peerReadReceiptAt = api.peerReadReceiptAt(currentChat.id, currentChat.peerUserId)
                            lastReceiptRefresh = System.currentTimeMillis()
                        }
                        if (selected?.id == currentChat.id && latest.isNotEmpty()) {
                            messages = (messages + latest).distinctBy { it.id }.sortedWith(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                            withContext(Dispatchers.IO) {
                                localCache.saveMessages(store.userId.orEmpty(), currentChat.id, messages)
                            }
                            val newest = latest.maxWithOrNull(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                            if (newest != null) {
                                val currentTimestamp = lastSyncedMessageTimestamp
                                val currentId = lastSyncedMessageId
                                if (currentTimestamp == null || newest.createdAt > currentTimestamp ||
                                    (newest.createdAt == currentTimestamp && newest.id > currentId.orEmpty())) {
                                    lastSyncedMessageTimestamp = newest.createdAt
                                    lastSyncedMessageId = newest.id
                                }
                            }
                        }
                    } else if (System.currentTimeMillis() - lastReceiptRefresh >= if (lowDataMode) 180_000L else 60_000L) {
                        val latestChats = api.chats()
                        chats = latestChats
                        withContext(Dispatchers.IO) {
                            localCache.saveChats(store.userId.orEmpty(), latestChats)
                        }
                        lastReceiptRefresh = System.currentTimeMillis()
                    }
                    retryDelay = 2_500L
                } catch (_: Exception) {
                    // Back off only on actual request failures; normal refresh cadence stays fast.
                    retryDelay = (retryDelay * 2).coerceAtMost(30_000L)
                }
            }
        }
    }

    BackHandler(enabled = signedIn && (selected != null || settingsOpen || createGroupOpen || homeTab != "chats")) {
        when {
            editingTarget != null -> editingTarget = null
            createGroupOpen -> createGroupOpen = false
            selected != null -> { selected = null; messages = emptyList(); replyTarget = null; loadChats() }
            settingsOpen -> { settingsOpen = false; error = ""; notice = "" }
            homeTab != "chats" -> homeTab = "chats"
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, secondary = Accent2, background = Bg, surface = Surface1,
            onBackground = MainText, onSurface = MainText
        )
    ) {
        Surface(Modifier.fillMaxSize().then(if (motionEnabled) Modifier.animateContentSize(tween(motionDuration)) else Modifier), color = Bg) {
            when {
                !signedIn -> {
                    Column(
                        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF121D32), Bg, Bg)))
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        verticalArrangement = Arrangement.Top
                    ) {
                        Box(Modifier.size(62.dp).clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(Accent, Accent2))), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ChatBubbleOutline, null, tint = Color.White, modifier = Modifier.size(31.dp))
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("nexura", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = MainText, letterSpacing = (-1).sp)
                        Text("Твоё пространство для общения", color = SecondaryText, fontSize = 15.sp, modifier = Modifier.padding(top = 5.dp, bottom = 28.dp))
                        OutlinedButton(
                            onClick = {
                                val redirect = java.net.URLEncoder.encode(NexuraApi.AUTH_REDIRECT, "UTF-8")
                                val url = "${NexuraApi.BASE_URL}/auth/v1/authorize?provider=custom%3Atelegram&redirect_to=$redirect"
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MainText)
                        ) { Text("Продолжить с Telegram", fontWeight = FontWeight.SemiBold) }
                        Text("или войдите по электронной почте", color = SecondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 22.dp, bottom = 8.dp))
                        if (phoneMode) {
                            AuthField(phone, { phone = it; smsSent = false }, "Номер телефона", "+49 123 456789", keyboard = ImeAction.Next)
                            if (smsSent) AuthField(phoneCode, { phoneCode = it.filter(Char::isDigit).take(8) }, "Код из SMS", "Введите код")
                            Text("Используйте международный формат номера", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        } else {
                            if (register) {
                                AuthField(displayName, { displayName = it }, "Ваше имя", "Как к вам обращаться")
                            }
                            AuthField(email, { email = it }, "Email", "name@example.com", keyboard = ImeAction.Next)
                            OutlinedTextField(
                                value = password, onValueChange = { password = it },
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                label = { Text("Пароль") }, singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                shape = RoundedCornerShape(16.dp),
                                colors = authFieldColors()
                            )
                        }
                        if (error.isNotBlank()) Text(error, color = Danger, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
                        if (notice.isNotBlank()) Text(notice, color = Success, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    busy = true; error = ""; notice = ""
                                    try {
                                        if (phoneMode) {
                                            if (!smsSent) {
                                                api.sendPhoneCode(phone)
                                                smsSent = true
                                                notice = "Код отправлен на $phone"
                                            } else {
                                                api.verifyPhoneCode(phone, phoneCode)
                                                usernameSetupRequired = false
                                                signedIn = true
                                            }
                                        } else {
                                            if (register) {
                                                api.signUp(email.trim(), password, displayName.trim())
                                                // Create the profile row before allowing username submission.
                                                val newProfile = api.myProfile()
                                                profileName = newProfile.displayName
                                                profileUsername = newProfile.username
                                                usernameDraft = newProfile.username
                                                usernameSetupRequired = newProfile.username.isBlank()
                                            } else {
                                                api.signIn(email.trim(), password)
                                                usernameSetupRequired = false
                                            }
                                            // Successful auth methods have already validated and persisted
                                            // the session on Dispatchers.IO; do not decrypt preferences on UI.
                                            signedIn = true
                                        }
                                    } catch (e: Exception) { error = e.message ?: "Не удалось выполнить вход" }
                                    finally { busy = false }
                                }
                            },
                            enabled = !busy && if (phoneMode) phone.startsWith("+") && phone.count { it.isDigit() } in 8..15 && (!smsSent || phoneCode.length in 4..8)
                                else email.contains("@") && password.length >= 6 && (!register || displayName.isNotBlank()),
                            modifier = Modifier.fillMaxWidth().padding(top = 18.dp).height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) { Text(if (busy) "Подождите…" else if (phoneMode) if (smsSent) "Подтвердить код" else "Получить SMS-код" else if (register) "Создать аккаунт" else "Войти", fontWeight = FontWeight.SemiBold) }
                        if (!phoneMode) {
                            OutlinedButton(
                                onClick = { },
                                enabled = false,
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(50.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = SecondaryText,
                                    disabledContentColor = SecondaryText.copy(alpha = 0.8f)
                                )
                            ) { Text("Регистрация через Telegram · Скоро", fontWeight = FontWeight.Medium) }
                            Text("Вход через Telegram находится в разработке", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp))
                            TextButton(onClick = { register = !register; error = ""; notice = "" }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                                Text(if (register) "Уже есть аккаунт? Войти" else "Создать аккаунт")
                            }
                            if (!register) TextButton(
                                onClick = {
                                    scope.launch {
                                        busy = true; error = ""; notice = ""
                                        try {
                                            api.resendConfirmation(email.trim())
                                            notice = "Если адрес зарегистрирован, письмо подтверждения будет отправлено."
                                        } catch (e: Exception) { error = e.message ?: "Не удалось отправить письмо" }
                                        finally { busy = false }
                                    }
                                }, enabled = !busy && email.contains("@"), modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) { Text("Отправить письмо повторно", color = SecondaryText, fontSize = 12.sp) }
                        }
                        Text("Защищённое пространство для ваших разговоров", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 18.dp))
                    }
                }
                signedIn && usernameSetupRequired -> {
                    Column(
                        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17102A), Bg)))
                            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 36.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Accent, Accent2))), contentAlignment = Alignment.Center) {
                            Text("@", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Создайте username", color = MainText, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 22.dp))
                        Text("Это уникальное имя будет видно другим пользователям и поможет находить вас в Nexura. Продолжить без него нельзя.", color = SecondaryText, fontSize = 14.sp, modifier = Modifier.padding(top = 9.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        OutlinedTextField(
                            value = usernameDraft,
                            onValueChange = { usernameDraft = it.lowercase(java.util.Locale.US).filter { ch -> ch.isLetterOrDigit() || ch == '_' }.take(24) },
                            modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                            singleLine = true,
                            leadingIcon = { Text("@", color = Accent, fontWeight = FontWeight.Bold) },
                            placeholder = { Text("username") },
                            shape = RoundedCornerShape(16.dp),
                            colors = authFieldColors()
                        )
                        Text("3–24 символа · латиница, цифры и _ · первая буква — латинская", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 7.dp))
                        if (error.isNotBlank()) Text(error, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    savingUsername = true; error = ""
                                    try {
                                        api.updateMyUsername(usernameDraft)
                                        profileUsername = usernameDraft.trim().removePrefix("@").lowercase(java.util.Locale.US)
                                        usernameDraft = profileUsername
                                        usernameSetupRequired = false
                                        notice = "Username @${profileUsername} сохранён."
                                    } catch (e: Exception) { error = e.message ?: "Не удалось сохранить username" }
                                    finally { savingUsername = false }
                                }
                            },
                            enabled = !savingUsername && usernameDraft.matches(Regex("^[a-z][a-z0-9_]{2,23}$")),
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp).height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) { Text(if (savingUsername) "Проверяем и сохраняем…" else "Продолжить") }
                    }
                }
                selected == null && settingsOpen -> {
                    Column(Modifier.fillMaxSize()) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                        Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { settingsOpen = false; error = ""; notice = "" }) { Icon(Icons.Default.ArrowBack, "Назад", tint = MainText) }
                            Text("Настройки", color = MainText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                        Card(
                            Modifier.fillMaxWidth().padding(bottom = 18.dp)
                                .then(if (motionEnabled) Modifier.animateContentSize(tween(motionDuration)) else Modifier),
                            colors = CardDefaults.cardColors(containerColor = Surface1),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Анимации интерфейса", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text("Настройте плавность переходов и отклик элементов.", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
                                listOf("full" to "Полные", "minimal" to "Минимальные", "off" to "Выключены").forEach { (value, label) ->
                                    Row(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                motionMode = value
                                                context.getSharedPreferences("nexura_ui_preferences", Context.MODE_PRIVATE)
                                                    .edit().putString("motion_mode", value).apply()
                                            }.padding(vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = motionMode == value,
                                            onClick = {
                                                motionMode = value
                                                context.getSharedPreferences("nexura_ui_preferences", Context.MODE_PRIVATE)
                                                    .edit().putString("motion_mode", value).apply()
                                            },
                                            colors = RadioButtonDefaults.colors(selectedColor = Accent)
                                        )
                                        Text(label, color = MainText, modifier = Modifier.padding(start = 8.dp))
                                    }
                                }
                            }
                        }
                        Text("АККАУНТ", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Card(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 22.dp), colors = CardDefaults.cardColors(containerColor = Surface1), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.clickable { avatarPicker.launch("image/*") }) {
                                        if (profilePhotoUri != null) AsyncImage(model = profilePhotoUri, contentDescription = "Фото профиля", modifier = Modifier.size(58.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                        else Avatar(profileName.ifBlank { "Ваш профиль" }, profileAvatar)
                                    }
                                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                                        Text(profileName.ifBlank { "Ваш аккаунт Nexura" }, color = MainText, fontWeight = FontWeight.SemiBold)
                                        Text("Нажмите на фото, чтобы изменить", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    TextButton(onClick = { avatarPicker.launch("image/*") }) { Text("Фото") }
                                }
                                HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Surface2)
                                Card(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp).animateContentSize(), colors = CardDefaults.cardColors(containerColor = Surface1), shape = RoundedCornerShape(18.dp)) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("Обложка профиля", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Box(Modifier.fillMaxWidth().padding(top = 9.dp).height(126.dp).clip(RoundedCornerShape(15.dp)).background(Surface2).border(1.dp, Accent.copy(alpha = 0.22f), RoundedCornerShape(15.dp)).clickable { bannerPicker.launch("*/*") }, contentAlignment = Alignment.Center) {
                                            val bannerModel: Any? = bannerPhotoUri ?: profileBannerUrl.takeIf { it.isNotBlank() }
                                            when {
                                                bannerPhotoUri != null && context.contentResolver.getType(bannerPhotoUri!!)?.startsWith("video/") == true -> MutedVideoBanner(bannerPhotoUri.toString(), Modifier.fillMaxSize())
                                                isVideoCover(profileBannerUrl) -> MutedVideoBanner(profileBannerUrl, Modifier.fillMaxSize())
                                                bannerModel != null -> AsyncImage(model = bannerModel, contentDescription = "Обложка профиля", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Image, null, tint = Color.White, modifier = Modifier.size(27.dp)); Text("Добавить фото или видео без звука", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
                                            }
                                            Surface(Modifier.align(Alignment.BottomEnd).padding(8.dp), color = Color(0x99000000), shape = CircleShape) { Icon(Icons.Default.Edit, "Изменить обложку", tint = Color.White, modifier = Modifier.padding(8.dp).size(17.dp)) }
                                        }
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text("Фото или видео · без звука", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                            if (profileBannerUrl.isNotBlank() || bannerPhotoUri != null) TextButton(onClick = { profileBannerUrl = ""; bannerPhotoUri = null }) { Text("Удалить", color = Danger) }
                                            TextButton(onClick = { bannerPicker.launch("*/*") }) { Text("Заменить", color = Accent) }
                                        }
                                    }
                                }
                                Text("Имя в Nexura", color = SecondaryText, fontSize = 12.sp)
                                OutlinedTextField(value = profileName, onValueChange = { profileName = it.take(40) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true, placeholder = { Text("Ваше имя") }, shape = RoundedCornerShape(12.dp), colors = authFieldColors())
                                Text("Уникальный username", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
                                OutlinedTextField(value = profileUsername, onValueChange = { profileUsername = it.lowercase(java.util.Locale.US).filter { ch -> ch.isLetterOrDigit() || ch == '_' }.take(24) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true, leadingIcon = { Text("@", color = Accent) }, placeholder = { Text("username") }, shape = RoundedCornerShape(12.dp), colors = authFieldColors())
                                Text("Username обязателен: 3–24 символа, латиница, цифры и _. Его можно менять, но нельзя удалить.", color = SecondaryText, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
                                Text("Аватар", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp, bottom = 7.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("🙂", "😎", "🦊", "🐼", "🐸", "🐱", "🚀", "🌙").forEach { emoji ->
                                        Box(Modifier.size(38.dp).clip(CircleShape).background(if (profileAvatar == emoji) Accent.copy(alpha = 0.25f) else Surface2).clickable { profileAvatar = emoji; profilePhotoUri = null }, contentAlignment = Alignment.Center) { Text(emoji, fontSize = 21.sp) }
                                    }
                                }
                                Text("О себе", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
                                OutlinedTextField(value = profileBio, onValueChange = { profileBio = it.take(160) }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3, placeholder = { Text("Расскажите немного о себе") }, shape = RoundedCornerShape(12.dp), colors = authFieldColors())
                                Text("${profileBio.length}/160", color = SecondaryText, fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                                Text("Возраст (необязательно)", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, bottom = 5.dp))
                                OutlinedTextField(value = profileAge, onValueChange = { profileAge = it.filter(Char::isDigit).take(3) }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Например, 25") }, shape = RoundedCornerShape(12.dp), colors = authFieldColors())
                                Button(onClick = { scope.launch {
                                    savingProfile = true; error = ""; notice = ""
                                    try {
                                        if (!profileUsername.matches(Regex("^[a-z][a-z0-9_]{2,23}$"))) {
                                            throw IOException("Username обязателен: 3–24 символа, латинские буквы, цифры и _.")
                                        }
                                        if (bannerPhotoUri != null) {
                                             val uri = bannerPhotoUri!!
                                             val bytes = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: throw IOException("Не удалось прочитать обложку") }
                                             val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                                             profileBannerUrl = withContext(Dispatchers.IO) {
                                                 if (mime.startsWith("video/")) api.uploadProfileBannerVideo(bytes, mime)
                                                 else api.uploadProfileBanner(bytes, mime)
                                             }
                                             bannerPhotoUri = null
                                         }
                                         if (profilePhotoUri != null) {
                                            val uri = profilePhotoUri!!
                                            val bytes = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: throw IOException("Не удалось прочитать фотографию") }
                                            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                                            profileAvatar = withContext(Dispatchers.IO) { api.uploadAvatar(bytes, mime) }
                                            profilePhotoUri = null
                                        }
                                        val age = profileAge.toIntOrNull()
                                        if (profileAge.isNotBlank() && age == null) throw IOException("Проверьте возраст")
                                        api.updateMyProfile(profileName, profileAvatar, profileBio, age, profileBannerUrl)
                                        profileBannerUrl = api.myProfile().bannerUrl
                                        if (profileUsername != usernameDraft) {
                                            api.updateMyUsername(profileUsername)
                                            usernameDraft = profileUsername
                                        }
                                        notice = "Профиль сохранён."
                                    } catch (e: Exception) { error = e.message ?: "Не удалось сохранить профиль" }
                                    finally { savingProfile = false }
                                } }, enabled = !savingProfile && profileName.isNotBlank() && profileUsername.matches(Regex("^[a-z][a-z0-9_]{2,23}$")), modifier = Modifier.fillMaxWidth().padding(top = 14.dp), shape = RoundedCornerShape(12.dp)) { Text(if (savingProfile) "Сохраняем…" else "Сохранить профиль") }
                                HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Surface2)
                                Text("ID пользователя", color = SecondaryText, fontSize = 12.sp)
                                Text(store.userId ?: "Не определён", color = MainText, fontSize = 12.sp)
                            }
                        }
                        Text("УВЕДОМЛЕНИЯ", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Card(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 20.dp), colors = CardDefaults.cardColors(containerColor = Surface1), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Push-уведомления", color = MainText, fontWeight = FontWeight.SemiBold)
                                        Text("Сообщения приходят, даже когда Nexura закрыта.", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = notificationPrefs.pushEnabled,
                                        enabled = !savingNotificationPrefs,
                                        onCheckedChange = { enabled ->
                                            val previous = notificationPrefs
                                            notificationPrefs = previous.copy(pushEnabled = enabled)
                                            savingNotificationPrefs = true
                                            scope.launch {
                                                try {
                                                    notificationPrefs = api.saveNotificationPreferences(notificationPrefs)
                                                    notice = if (enabled) "Push-уведомления включены." else "Push-уведомления выключены."
                                                } catch (e: Exception) {
                                                    notificationPrefs = previous
                                                    error = e.message ?: "Не удалось сохранить уведомления"
                                                } finally { savingNotificationPrefs = false }
                                            }
                                        }
                                    )
                                }
                                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Surface2)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val systemNotificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            if (systemNotificationsEnabled) "Уведомления Android разрешены" else "Уведомления заблокированы Android",
                                            color = if (systemNotificationsEnabled) Success else Danger,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text("Проверьте разрешение системы и настройки канала.", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    TextButton(onClick = {
                                        val settingsIntent = if (Build.VERSION.SDK_INT >= 26) {
                                            Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        } else {
                                            Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                                .setData(Uri.parse("package:${context.packageName}"))
                                        }
                                        context.startActivity(settingsIntent)
                                    }) { Text("Открыть") }
                                }
                                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Surface2)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Звук", color = MainText, fontWeight = FontWeight.Medium)
                                        Text("Звуковой сигнал для новых сообщений.", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = notificationPrefs.soundEnabled,
                                        enabled = !savingNotificationPrefs,
                                        onCheckedChange = { enabled ->
                                            val previous = notificationPrefs
                                            notificationPrefs = previous.copy(soundEnabled = enabled)
                                            savingNotificationPrefs = true
                                            scope.launch {
                                                try {
                                                    notificationPrefs = api.saveNotificationPreferences(notificationPrefs)
                                                    context.getSharedPreferences("nexura_notification_settings", Context.MODE_PRIVATE).edit().putBoolean("sound_enabled", enabled).apply()
                                                    notice = "Настройка звука сохранена."
                                                } catch (e: Exception) {
                                                    notificationPrefs = previous
                                                    error = e.message ?: "Не удалось сохранить звук"
                                                } finally { savingNotificationPrefs = false }
                                            }
                                        }
                                    )
                                }
                                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Surface2)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Вибрация", color = MainText, fontWeight = FontWeight.Medium)
                                        Text("Вибрация при получении сообщения.", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = notificationPrefs.vibrationEnabled,
                                        enabled = !savingNotificationPrefs,
                                        onCheckedChange = { enabled ->
                                            val previous = notificationPrefs
                                            notificationPrefs = previous.copy(vibrationEnabled = enabled)
                                            savingNotificationPrefs = true
                                            scope.launch {
                                                try {
                                                    notificationPrefs = api.saveNotificationPreferences(notificationPrefs)
                                                    context.getSharedPreferences("nexura_notification_settings", Context.MODE_PRIVATE).edit().putBoolean("vibration_enabled", enabled).apply()
                                                    notice = "Настройка вибрации сохранена."
                                                } catch (e: Exception) {
                                                    notificationPrefs = previous
                                                    error = e.message ?: "Не удалось сохранить вибрацию"
                                                } finally { savingNotificationPrefs = false }
                                            }
                                        }
                                    )
                                }
                                Text("Отдельный чат можно заглушить из меню этого чата.", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                        Text("СЕТЬ И ТРАФИК", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Card(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 20.dp), colors = CardDefaults.cardColors(containerColor = Surface1), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Режим 2G / слабый интернет", color = MainText, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "Меньше фоновых запросов. Текстовые сообщения сохраняются на устройстве и отправляются автоматически, когда связь восстановится.",
                                            color = SecondaryText, fontSize = 11.sp
                                        )
                                    }
                                    Switch(
                                        checked = lowDataMode,
                                        onCheckedChange = { enabled ->
                                            lowDataMode = enabled
                                            context.getSharedPreferences("nexura_network", Context.MODE_PRIVATE)
                                                .edit().putBoolean("low_data_mode", enabled).apply()
                                            notice = if (enabled) "Включён режим слабого интернета." else "Обычный режим сети включён."
                                        }
                                    )
                                }
                                if (lowDataMode) {
                                    Text("РЕЖИМ ВКЛЮЧЁН · синхронизация экономит трафик", color = Success, fontSize = 10.sp,
                                        modifier = Modifier.padding(top = 10.dp), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Text("ПРИВАТНОСТЬ", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Card(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 20.dp), colors = CardDefaults.cardColors(containerColor = Surface1), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Показывать статус «В сети»", color = MainText, fontWeight = FontWeight.Medium)
                                        Text("Если выключить, другие не увидят время последнего посещения.", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    Switch(checked = showOnlineStatus, enabled = !savingPrivacy, onCheckedChange = { enabled ->
                                        val old = showOnlineStatus
                                        showOnlineStatus = enabled
                                        scope.launch {
                                            savingPrivacy = true
                                            try { api.updatePrivacySettings(enabled, readReceiptsEnabled); notice = "Настройки приватности сохранены." }
                                            catch (e: Exception) { showOnlineStatus = old; error = e.message ?: "Не удалось сохранить приватность" }
                                            finally { savingPrivacy = false }
                                        }
                                    })
                                }
                                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Surface2)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Отчёты о прочтении", color = MainText, fontWeight = FontWeight.Medium)
                                        Text("При отключении собеседник не увидит, что вы прочитали сообщения.", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    Switch(checked = readReceiptsEnabled, enabled = !savingPrivacy, onCheckedChange = { enabled ->
                                        val old = readReceiptsEnabled
                                        readReceiptsEnabled = enabled
                                        scope.launch {
                                            savingPrivacy = true
                                            try { api.updatePrivacySettings(showOnlineStatus, enabled); notice = "Настройки приватности сохранены." }
                                            catch (e: Exception) { readReceiptsEnabled = old; error = e.message ?: "Не удалось сохранить приватность" }
                                            finally { savingPrivacy = false }
                                        }
                                    })
                                }
                                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Surface2)
                                Text("Заблокированные пользователи", color = MainText, fontWeight = FontWeight.SemiBold)
                                if (blockedUsers.isEmpty()) Text("Список пуст", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                else blockedUsers.forEach { blocked ->
                                    Row(Modifier.fillMaxWidth().padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Avatar(blocked.displayName, blocked.avatar)
                                        Text(blocked.displayName, color = MainText, modifier = Modifier.weight(1f).padding(start = 10.dp), maxLines = 1)
                                        TextButton(onClick = {
                                            scope.launch {
                                                try { api.unblockUser(blocked.id); blockedUsers = blockedUsers.filterNot { it.id == blocked.id }; notice = "Пользователь разблокирован." }
                                                catch (e: Exception) { error = e.message ?: "Не удалось разблокировать" }
                                            }
                                        }) { Text("Разблокировать") }
                                    }
                                }
                            }
                        }
                        Text("СЕАНС И БЕЗОПАСНОСТЬ", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Card(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = Surface1), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Сквозное шифрование", color = MainText, fontWeight = FontWeight.SemiBold)
                                Text(e2eeStatus, color = if (e2eeStatus.startsWith("Устройство зарегистрировано") || e2eeStatus.startsWith("Защита обновлена")) Success else Color(0xFFFFC56E), fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                                val client = e2eeClient
                                val bundle = runCatching { JSONObject(if (client?.hasLocalDevice() == true) client.ensureDevice() else "{}") }.getOrNull()
                                if (client != null && bundle != null && bundle.has("curve25519") && bundle.has("ed25519")) {
                                    Text("Отпечаток этого устройства", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp))
                                    Text(client.deviceFingerprint(bundle.getString("curve25519"), bundle.getString("ed25519")), color = MainText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("Текст, фото и видео шифруются до отправки. Чтобы после переустановки Nexura снова читать старую историю, создайте облачную резервную копию ниже и сохраните ключ восстановления вне телефона. Без него сервер не сможет расшифровать ваши сообщения.", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
                                if (client != null && client.hasLocalDevice()) {
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            backupBusy = true
                                            error = ""
                                            notice = ""
                                            try {
                                                val code = client.createRecoveryCode()
                                                backupRecoveryCode = code
                                                api.uploadE2eeBackup(client)
                                                notice = "Зашифрованная копия сохранена. Сохраните ключ восстановления отдельно."
                                            } catch (e: Exception) { error = e.message ?: "Не удалось создать резервную копию" }
                                            finally { backupBusy = false }
                                        }
                                    }, enabled = !backupBusy, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), shape = RoundedCornerShape(12.dp)) {
                                        Text(if (backupBusy) "Создаём копию…" else "Создать / обновить резервную копию")
                                    }
                                    val savedCode = backupRecoveryCode.ifBlank { client.recoveryCode().orEmpty() }
                                    if (savedCode.isNotBlank()) {
                                        Text("КЛЮЧ ВОССТАНОВЛЕНИЯ · СОХРАНИТЕ ВНЕ ТЕЛЕФОНА", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                                        Text(savedCode, color = MainText, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).background(Surface2, RoundedCornerShape(8.dp)).clickable {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Nexura recovery key", savedCode))
                                            notice = "Ключ скопирован. Храните его в надёжном месте."
                                        }.padding(10.dp))
                                        Text("Без этого ключа сервер не сможет восстановить копию. Не отправляйте его никому.", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                                    }
                                }
                            }
                        }
                        if (e2eeClient?.hasLocalDevice() == true) {
                            Card(Modifier.fillMaxWidth().padding(top = 10.dp), colors = CardDefaults.cardColors(containerColor = Surface1), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Устройства с доступом к E2EE", color = MainText, fontWeight = FontWeight.SemiBold)
                                    Text("Отозванное устройство больше не получит новые ключи и не сможет отправлять защищённые сообщения от этой идентичности.", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                                    if (ownE2eeDevices.isEmpty()) {
                                        Text("Активные устройства не найдены. Обновите список.", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                                    } else {
                                        ownE2eeDevices.forEachIndexed { index, device ->
                                            val currentDevice = device.deviceId == e2eeClient?.deviceId()
                                            if (index > 0) HorizontalDivider(Modifier.padding(vertical = 10.dp), color = Surface2)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Lock, null, tint = if (currentDevice) Success else Accent, modifier = Modifier.size(20.dp))
                                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                                    Text(if (currentDevice) "Это устройство" else "Другое устройство", color = MainText, fontWeight = FontWeight.Medium)
                                                    Text("ID: ${device.deviceId.take(8)}…", color = SecondaryText, fontSize = 11.sp)
                                                }
                                                if (currentDevice) {
                                                    Text("Текущее", color = Success, fontSize = 11.sp)
                                                } else {
                                                    TextButton(enabled = !busy, onClick = { deviceToRevoke = device }) {
                                                        Text("Отозвать", color = Danger)
                                                    }
                                                }
                                            }
                                            Text("Отпечаток: ${runCatching { e2eeClient?.deviceFingerprint(device.curve25519Key, device.ed25519Key) }.getOrNull().orEmpty()}", color = SecondaryText, fontSize = 10.sp, modifier = Modifier.padding(start = 30.dp, top = 3.dp))
                                        }
                                    }
                                }
                            }
                        }
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Surface1), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Авторизация", color = MainText, fontWeight = FontWeight.SemiBold)
                                Text("Сессия хранится на устройстве в зашифрованном виде.", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                                OutlinedButton(onClick = { scope.launch { busy = true; error = ""; notice = ""; try { api.refreshSession(); chats = api.chats(); notice = "Сессия успешно обновлена." } catch (e: Exception) { error = e.message ?: "Не удалось обновить сессию" } finally { busy = false } } }, enabled = !busy, modifier = Modifier.fillMaxWidth().padding(top = 14.dp), shape = RoundedCornerShape(13.dp)) { Text(if (busy) "Проверяем…" else "Проверить и обновить сессию") }
                                OutlinedButton(onClick = { showTerminateOthersDialog = true }, enabled = !busy, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)) {
                                    Icon(Icons.Default.Lock, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Завершить сеансы на других устройствах")
                                }
                                Text("Текущий вход останется активным. На других устройствах потребуется войти заново.", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 7.dp))
                            }
                        }
                        if (error.isNotBlank()) Text(error, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
                        if (notice.isNotBlank()) Text(notice, color = Success, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                        OutlinedButton(onClick = { showLogoutDialog = true }, modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 28.dp).height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)) { Text("Выйти из аккаунта") }
                        }
                        AudioMiniPlayer()
                        Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
                            NexuraBottomBar(
                                selected = if (settingsOpen) "settings" else homeTab,
                                profileSelected = homeTab == "profile" && !settingsOpen,
                                onSelect = { tab ->
                                    if (tab == "settings") { settingsOpen = true; createGroupOpen = false } else { homeTab = tab; settingsOpen = false; createGroupOpen = false }
                                    if (tab == "social") scope.launch {
                                        socialBusy = true
                                        try { socialStories = api.activeStories(); socialPhotos = api.profilePhotos(store.userId.orEmpty()) }
                                        catch (e: Exception) { error = e.message ?: "Не удалось загрузить сообщество" }
                                        finally { socialBusy = false }
                                    }
                                },
                                onProfile = { settingsOpen = false; homeTab = "profile"; scope.launch { try { val p = api.myProfile(); profileName = p.displayName; profileEmail = api.currentUserEmail(); profileUsername = p.username; usernameDraft = p.username; profileAvatar = p.avatar.ifBlank { "🙂" }; profileBio = p.bio; profileAge = p.age?.toString().orEmpty(); profileBannerUrl = p.bannerUrl; socialPhotos = api.profilePhotos(store.userId.orEmpty()); socialStories = api.activeStories().filter { it.userId == store.userId } } catch (e: Exception) { error = e.message ?: "Не удалось загрузить профиль" } } }
                            )
                        }
                    }
                    if (showLogoutDialog) AlertDialog(onDismissRequest = { showLogoutDialog = false }, title = { Text("Выйти из Nexura?") }, text = { Text("Вы сможете войти снова, используя свой способ авторизации. Выход не удаляет историю с сервера. Но при удалении приложения локальные ключи E2EE будут потеряны. Чтобы после переустановки читать старые сообщения, заранее создайте облачную резервную копию в настройках безопасности и сохраните ключ восстановления вне телефона.") }, confirmButton = { TextButton(onClick = { showLogoutDialog = false; scope.launch { busy = true; try { val e2eeToClear = e2eeClient; val serverSignOut = runCatching { api.signOut() }; val cacheClear = runCatching { e2eeToClear?.clearVolatileState() }; signedIn = false; chats = emptyList(); selected = null; settingsOpen = false; e2eeClient = null; e2eeStatus = "Шифрование не проверено"; notice = when { cacheClear.isFailure -> "Локальный выход выполнен, но временный E2EE-кэш не удалось полностью очистить. Закройте приложение и запустите снова."; serverSignOut.isFailure -> "Локальный выход выполнен. Сервер не подтвердил отзыв сессии; проверьте подключение и завершите другие сеансы отдельно."; else -> "" } } catch (e: Exception) { error = e.message ?: "Ошибка выхода" } finally { busy = false } } }) { Text("Выйти", color = Danger) } }, dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Отмена") } })
                    if (deviceToRevoke != null) AlertDialog(
                        onDismissRequest = { if (!busy) deviceToRevoke = null },
                        title = { Text("Отозвать E2EE-устройство?") },
                        text = { Text("Устройство ${deviceToRevoke?.deviceId?.take(8)}… будет отключено от E2EE. Его активные одноразовые ключи удалятся, а повторная регистрация с тем же ID будет заблокирована. Уже сохранённые данные не стираются, а вход в аккаунт может остаться активным. Для завершения всех остальных входов используйте отдельную кнопку ниже.") },
                        confirmButton = {
                            TextButton(enabled = !busy, onClick = {
                                val target = deviceToRevoke ?: return@TextButton
                                deviceToRevoke = null
                                scope.launch {
                                    busy = true; error = ""; notice = ""
                                    try {
                                        api.revokeOwnE2eeDevice(target.deviceId)
                                        ownE2eeDevices = api.ownE2eeDevices()
                                        notice = "Устройство отозвано. Его старая E2EE-идентичность больше не принимается сервером."
                                    } catch (e: Exception) {
                                        error = e.message ?: "Не удалось отозвать устройство"
                                    } finally { busy = false }
                                }
                            }) { Text(if (busy) "Отзываем…" else "Отозвать", color = Danger) }
                        },
                        dismissButton = { TextButton(enabled = !busy, onClick = { deviceToRevoke = null }) { Text("Отмена") } }
                    )
                    if (showTerminateOthersDialog) AlertDialog(
                        onDismissRequest = { if (!busy) showTerminateOthersDialog = false },
                        title = { Text("Завершить другие сеансы?") },
                        text = { Text("Nexura завершит все остальные сеансы входа в этот аккаунт. На других телефонах и компьютерах потребуется авторизоваться заново. Это устройство останется в аккаунте.") },
                        confirmButton = {
                            TextButton(enabled = !busy, onClick = {
                                showTerminateOthersDialog = false
                                scope.launch {
                                    busy = true; error = ""; notice = ""
                                    try {
                                        api.signOutOtherSessions()
                                        notice = "Все остальные сеансы входа завершены. Это устройство осталось подключённым."
                                    } catch (e: Exception) {
                                        error = e.message ?: "Не удалось завершить другие сеансы"
                                    } finally { busy = false }
                                }
                            }) { Text(if (busy) "Завершаем…" else "Завершить", color = Danger) }
                        },
                        dismissButton = { TextButton(enabled = !busy, onClick = { showTerminateOthersDialog = false }) { Text("Отмена") } }
                    )
                }
                selected == null -> {
                    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                        if (lowDataMode) {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp)
                                    .clip(RoundedCornerShape(14.dp)).background(Surface1)
                                    .clickable { settingsOpen = true }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("◉", color = Success, fontSize = 16.sp)
                                Column(Modifier.weight(1f).padding(start = 9.dp)) {
                                    Text("Режим слабого интернета включён", color = MainText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Экономия трафика · очередь сообщений активна", color = SecondaryText, fontSize = 10.sp)
                                }
                                Text("Изменить", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(76.dp).padding(top = 4.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
                            Text("NEXURA", color = Accent, fontSize = 28.sp, fontWeight = FontWeight.Medium, letterSpacing = 5.2.sp)
                            Box(Modifier.align(Alignment.CenterEnd)) {
                                IconButton(onClick = { homeMenuExpanded = true }) { Icon(Icons.Default.MoreVert, "Меню", tint = MainText, modifier = Modifier.size(25.dp)) }
                                DropdownMenu(expanded = homeMenuExpanded, onDismissRequest = { homeMenuExpanded = false }, containerColor = Surface1) {
                                    DropdownMenuItem(text = { Text("Настройки") }, leadingIcon = { Icon(Icons.Default.Settings, null) }, onClick = {
                                        homeMenuExpanded = false; settingsOpen = true; error = ""; notice = ""
                                        scope.launch {
                                            try {
                                                val p = api.myProfile()
                                                profileName = p.displayName; profileUsername = p.username; usernameDraft = p.username
                                                profileAvatar = p.avatar.ifBlank { "🙂" }; profileBio = p.bio; profileAge = p.age?.toString().orEmpty()
                                                profileBannerUrl = p.bannerUrl; bannerPhotoUri = null
                                                val privacy = api.privacySettings()
                                                showOnlineStatus = privacy.showOnlineStatus; readReceiptsEnabled = privacy.readReceiptsEnabled
                                                blockedUsers = api.blockedUsers(); ownE2eeDevices = api.ownE2eeDevices()
                                            } catch (e: Exception) { error = e.message ?: "Не удалось загрузить настройки" }
                                        }
                                    })
                                    DropdownMenuItem(text = { Text("Создать группу") }, leadingIcon = { Icon(Icons.Default.GroupAdd, null) }, onClick = {
                                        homeMenuExpanded = false; createGroupOpen = true; groupTitle = ""; groupSearch = ""
                                        groupUsers = emptyList(); selectedGroupUsers = emptySet(); error = ""
                                    })
                                }
                            }
                        }
                        if (homeTab == "chats") {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp)
                            ) {
                                item {
                                    Column(
                                        Modifier.width(72.dp).clickable { storyPicker.launch(arrayOf("image/*", "video/*")) },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(contentAlignment = Alignment.BottomEnd) {
                                            Box(
                                                Modifier.size(68.dp).clip(CircleShape)
                                                    .background(Surface1)
                                                    .border(2.5.dp, Accent, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    Modifier.size(56.dp).clip(CircleShape)
                                                        .background(Surface2),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Avatar(profileName.ifBlank { "Моя история" }, profileAvatar)
                                                }
                                            }
                                            Box(
                                                Modifier.size(23.dp).clip(CircleShape).background(Accent)
                                                    .border(2.dp, Bg, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) { Icon(Icons.Default.Add, null, tint = Bg, modifier = Modifier.size(16.dp)) }
                                        }
                                        Text("Моя история", color = MainText, fontSize = 10.sp, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
                                    }
                                }
                                items(
                                    socialStories.filter { it.userId != store.userId }
                                        .groupBy { it.userId }.values.toList(),
                                    key = { it.first().userId }
                                ) { ownerStories ->
                                    val orderedStories = ownerStories.sortedByDescending { it.createdAt }
                                    val story = orderedStories.first()
                                    val storyOwner = contactsUsers.firstOrNull { it.id == story.userId }
                                    val segmentCount = orderedStories.size
                                    Column(
                                        Modifier.width(72.dp).clickable {
                                            socialStoryQueue = orderedStories
                                             selectedSocialStory = story
                                             storyMuted = true
                                             scope.launch { runCatching { socialStoryLikes = api.storyReaction(story.id) } }
                                        },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                                            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                                                val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx())
                                                val gap = if (segmentCount > 1) 7f else 0f
                                                val segmentSweep = 360f / segmentCount - gap
                                                repeat(segmentCount) { index ->
                                                    drawArc(
                                                        color = Accent,
                                                        startAngle = -90f + index * (360f / segmentCount) + gap / 2f,
                                                        sweepAngle = segmentSweep,
                                                        useCenter = false,
                                                        style = stroke
                                                    )
                                                }
                                            }
                                            Box(
                                                Modifier.size(56.dp).clip(CircleShape)
                                                    .background(Surface1)
                                                    .border(1.dp, Surface2, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (storyOwner != null) Avatar(storyOwner.displayName, storyOwner.avatar)
                                                else AsyncImage(
                                                    model = story.mediaUrl,
                                                    contentDescription = "Открыть историю",
                                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                        }
                                        Text(
                                            storyOwner?.displayName ?: story.caption.ifBlank { "История" },
                                            color = MainText, fontSize = 10.sp, maxLines = 1,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = chatFilter,
                                onValueChange = { chatFilter = it },
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp).heightIn(min = 52.dp),
                                singleLine = true,
                                placeholder = { Text("Поиск чатов", fontSize = 14.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = SecondaryText) },
                                trailingIcon = {
                                    if (chatFilter.isNotBlank()) IconButton(onClick = { chatFilter = "" }) {
                                        Text("×", color = SecondaryText, fontSize = 22.sp)
                                    }
                                },
                                shape = RoundedCornerShape(28.dp),
                                colors = authFieldColors()
                            )
                        }
                        if (createGroupOpen) {
                            Card(
                                Modifier.fillMaxWidth().padding(top = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = Surface1),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier.size(44.dp).clip(RoundedCornerShape(15.dp))
                                                .background(Surface1).border(1.dp, Surface2, RoundedCornerShape(15.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.GroupAdd, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                        }
                                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                            Text("Новая группа", color = MainText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                            Text("Общий чат для ваших людей", color = SecondaryText, fontSize = 12.sp)
                                        }
                                        IconButton(onClick = { createGroupOpen = false }) {
                                            Icon(Icons.Default.Close, "Закрыть", tint = SecondaryText)
                                        }
                                    }
                                    OutlinedTextField(
                                        value = groupTitle,
                                        onValueChange = { groupTitle = it.take(60) },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        label = { Text("Название группы") },
                                        placeholder = { Text("Например, Друзья") },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = authFieldColors()
                                    )
                                    Text("Добавить участников", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = groupSearch,
                                            onValueChange = { groupSearch = it; groupUsers = emptyList(); error = "" },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            placeholder = { Text("Имя или username") },
                                            leadingIcon = { Icon(Icons.Default.Search, null, tint = SecondaryText) },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = authFieldColors(),
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                            keyboardActions = KeyboardActions(onSearch = {
                                                if (groupSearch.trim().length >= 2 && !searching) scope.launch {
                                                    searching = true
                                                    error = ""
                                                    try { groupUsers = api.findUsers(groupSearch) }
                                                    catch (e: Exception) { error = e.message ?: "Не удалось найти участников" }
                                                    finally { searching = false }
                                                }
                                            })
                                        )
                                        IconButton(
                                            onClick = {
                                                if (groupSearch.trim().length >= 2 && !searching) scope.launch {
                                                    searching = true
                                                    error = ""
                                                    try { groupUsers = api.findUsers(groupSearch) }
                                                    catch (e: Exception) { error = e.message ?: "Не удалось найти участников" }
                                                    finally { searching = false }
                                                }
                                            },
                                            enabled = groupSearch.length >= 2 && !searching
                                        ) {
                                            Icon(Icons.Default.Search, "Найти", tint = Accent)
                                        }
                                    }
                                    if (groupUsers.isNotEmpty()) {
                                        Column(
                                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Surface2)
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            groupUsers.forEachIndexed { index, person ->
                                                Row(
                                                    Modifier.fillMaxWidth().clickable {
                                                        selectedGroupUsers = if (person.id in selectedGroupUsers) {
                                                            selectedGroupUsers - person.id
                                                        } else if (selectedGroupUsers.size >= 49) {
                                                            error = "В группе может быть не более 50 участников вместе с вами"
                                                            selectedGroupUsers
                                                        } else selectedGroupUsers + person.id
                                                    }.padding(vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Avatar(person.displayName, person.avatar)
                                                    Column(Modifier.weight(1f).padding(start = 11.dp)) {
                                                        Text(person.displayName, color = MainText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                                        Text(if (person.id in selectedGroupUsers) "Добавлен в группу" else "Пользователь Nexura", color = SecondaryText, fontSize = 11.sp)
                                                    }
                                                    Checkbox(
                                                        checked = person.id in selectedGroupUsers,
                                                        onCheckedChange = { checked ->
                                                            selectedGroupUsers = if (checked) {
                                                                if (selectedGroupUsers.size < 49) selectedGroupUsers + person.id
                                                                else { error = "В группе может быть не более 50 участников вместе с вами"; selectedGroupUsers }
                                                            } else selectedGroupUsers - person.id
                                                        }
                                                    )
                                                }
                                                if (index != groupUsers.lastIndex) Divider(color = SecondaryText.copy(alpha = 0.2f))
                                            }
                                        }
                                    } else {
                                        Text(
                                            "Найдите людей по имени или username и отметьте тех, кого хотите добавить.",
                                            color = SecondaryText, fontSize = 12.sp
                                        )
                                    }
                                    Row(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface2).padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.GroupAdd, null, tint = Accent, modifier = Modifier.size(19.dp))
                                        Text(
                                            "Выбрано: ${selectedGroupUsers.size} из 49 участников",
                                            color = MainText, fontWeight = FontWeight.Medium, fontSize = 13.sp,
                                            modifier = Modifier.padding(start = 9.dp).weight(1f)
                                        )
                                        Text("Вы — владелец", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                creatingGroup = true
                                                error = ""
                                                try {
                                                    val id = api.createGroup(groupTitle, selectedGroupUsers.toList())
                                                    val chat = ChatItem(id, groupTitle.trim(), "group", null)
                                                    createGroupOpen = false
                                                    selected = chat
                                                    messages = emptyList()
                                                    chats = api.chats()
                                                } catch (e: Exception) {
                                                    error = e.message ?: "Не удалось создать группу"
                                                } finally { creatingGroup = false }
                                            }
                                        },
                                        enabled = !creatingGroup && groupTitle.trim().length in 2..60 && selectedGroupUsers.size in 1..49,
                                        modifier = Modifier.fillMaxWidth().height(52.dp),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text(if (creatingGroup) "Создаём группу…" else "Создать группу", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                        if (homeTab == "profile") {
                            OwnProfileScreen(
                                modifier = Modifier.weight(1f),
                                name = profileName,
                                username = profileUsername,
                                email = profileEmail,
                                age = profileAge,
                                bio = profileBio,
                                avatar = profileAvatar,
                                bannerUrl = profileBannerUrl,
                                stories = socialStories,
                                photos = socialPhotos,
                                archive = socialArchive,
                                busy = socialBusy,
                                onEdit = { settingsOpen = true },
                                onOpenSettings = { settingsOpen = true },
                                onOpenArchive = { scope.launch { socialBusy = true; try { socialArchive = api.myStoryArchive() } catch (e: Exception) { error = e.message ?: "Не удалось загрузить архив" } finally { socialBusy = false } } },
                                onAddStory = { socialCaption = ""; storyPicker.launch(arrayOf("image/*", "video/*")) },
                                onOpenStory = { item -> socialStoryQueue = socialStories; selectedSocialStory = item; storyMuted = true; scope.launch { runCatching { socialStoryLikes = api.storyReaction(item.id) } } },
                                onAddPhoto = { socialCaption = ""; profilePhotoPublisher.launch(arrayOf("image/*")) },
                                onOpenPhoto = { item -> mediaViewerUri = Uri.parse(item.mediaUrl); mediaViewerType = "image" }
                            )
                        }
                        if (homeTab == "contacts") {
                            PeopleDirectoryScreen(
                                modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp),
                                users = contactsUsers,
                                query = contactsSearch,
                                loading = contactsLoading,
                                hasMore = contactsHasMore,
                                onQueryChange = { contactsSearch = it },
                                onLoadMore = {
                                    scope.launch {
                                        contactsLoading = true
                                        try {
                                            val next = api.listUsers(contactsSearch, contactsOffset, 50)
                                            contactsUsers = (contactsUsers + next).distinctBy { it.id }
                                            contactsOffset += next.size
                                            contactsHasMore = next.size == 50
                                        } catch (e: Exception) { error = e.message ?: "Не удалось загрузить ещё пользователей" }
                                        finally { contactsLoading = false }
                                    }
                                },
                                onOpenProfile = { person ->
                                    loadingProfile = true
                                    scope.launch {
                                        try {
                                            viewedProfile = api.userProfile(person.id)
                                            viewedPresence = api.userPresence(person.id)
                                            viewedProfilePhotos = api.profilePhotos(person.id)
                                            viewedProfileStories = api.activeStories().filter { it.userId == person.id }
                                            profileMedia = emptyList()
                                        } catch (e: Exception) { error = e.message ?: "Не удалось открыть профиль пользователя" }
                                        finally { loadingProfile = false }
                                    }
                                },
                                onMessage = { person ->
                                    scope.launch {
                                        try {
                                            val chatId = api.createDirect(person.id)
                                            val refreshed = api.chats()
                                            chats = refreshed
                                            val chat = refreshed.firstOrNull { it.id == chatId }
                                                ?: ChatItem(chatId, person.displayName, "direct", null, avatar = person.avatar, peerUserId = person.id)
                                            if (refreshed.none { it.id == chatId }) chats = refreshed + chat
                                            openChat(chat)
                                            homeTab = "chats"
                                        } catch (e: Exception) { error = e.message ?: "Не удалось открыть переписку" }
                                    }
                                }
                            )
                        }
                        if (homeTab == "social") {
                            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Сообщество", color = MainText, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                        Text("Истории и фотографии пользователей", color = SecondaryText, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { socialArchiveOpen = !socialArchiveOpen }) {
                                        Text(if (socialArchiveOpen) "К историям" else "Архив", color = Accent)
                                    }
                                }
                                OutlinedTextField(value = socialCaption, onValueChange = { socialCaption = it.take(500) },
                                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp), placeholder = { Text("Подпись к публикации") },
                                    shape = RoundedCornerShape(14.dp), colors = authFieldColors(), maxLines = 2)
                                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { storyPicker.launch(arrayOf("image/*", "video/*")) }, enabled = !socialBusy, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) { Text("＋ История") }
                                    OutlinedButton(onClick = { profilePhotoPublisher.launch(arrayOf("image/*")) }, enabled = !socialBusy, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) { Text("＋ Фото в профиль") }
                                }
                                if (socialBusy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp), color = Accent)
                                if (socialArchiveOpen) {
                                    Text("Архив историй · только вы", color = MainText, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
                                    if (socialArchive.isEmpty()) Text("Истории старше 24 часов появятся здесь. Архив виден только вам.", color = SecondaryText, fontSize = 12.sp)
                                    socialArchive.forEach { item ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(16.dp)).background(Surface1).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            if (item.mediaType == "video") {
                                                Box(
                                                    Modifier.size(76.dp).clip(RoundedCornerShape(12.dp)).background(Surface2)
                                                        .clickable { mediaViewerUri = Uri.parse(item.mediaUrl); mediaViewerType = "video" },
                                                    contentAlignment = Alignment.Center
                                                ) { Icon(Icons.Default.PlayArrow, "Открыть видео", tint = Color.White, modifier = Modifier.size(34.dp)) }
                                            } else {
                                                AsyncImage(model = item.mediaUrl, contentDescription = "История из архива", modifier = Modifier.size(76.dp).clip(RoundedCornerShape(12.dp)).clickable { mediaViewerUri = Uri.parse(item.mediaUrl); mediaViewerType = "image" }, contentScale = ContentScale.Crop)
                                            }
                                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                                Text(item.caption.ifBlank { "История" }, color = MainText, fontWeight = FontWeight.SemiBold)
                                                Text("Архив · только вам", color = SecondaryText, fontSize = 11.sp)
                                            }
                                            TextButton(onClick = { scope.launch { try { api.deleteSocialMedia(item, true); socialArchive = socialArchive.filterNot { it.id == item.id } } catch (e: Exception) { error = e.message ?: "Не удалось удалить историю" } } }) { Text("Удалить", color = Danger) }
                                        }
                                    }
                                } else {
                                    Text("Активные истории", color = MainText, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
                                    if (socialStories.isEmpty()) Text("Пока нет историй. Опубликуйте первую!", color = SecondaryText, fontSize = 12.sp)
                                    socialStories.forEach { item ->
                                        Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(16.dp)).background(Surface1).padding(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (item.mediaType == "video") {
                                                    VideoThumbnail(
                                                        uri = Uri.parse(item.mediaUrl),
                                                        modifier = Modifier.size(76.dp),
                                                        onClick = { mediaViewerUri = Uri.parse(item.mediaUrl); mediaViewerType = "video" }
                                                    )
                                                } else {
                                                    AsyncImage(model = item.mediaUrl, contentDescription = "Открыть историю", modifier = Modifier.size(76.dp).clip(RoundedCornerShape(12.dp)).clickable { mediaViewerUri = Uri.parse(item.mediaUrl); mediaViewerType = "image" }, contentScale = ContentScale.Crop)
                                                }
                                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                                    Text(if (item.userId == store.userId) "Ваша история" else "История пользователя", color = MainText, fontWeight = FontWeight.SemiBold)
                                                    Text(item.caption.ifBlank { if (item.mediaType == "video") "Видео" else "Фото" }, color = SecondaryText, fontSize = 11.sp)
                                                }
                                            }
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                TextButton(onClick = { scope.launch { socialInteractionBusy = true; try { socialStoryLikes = api.toggleStoryLike(item.id) } catch (e: Exception) { error = e.message ?: "Не удалось поставить лайк" } finally { socialInteractionBusy = false } } }) { Text("♥  Лайк", color = Accent) }
                                                if (item.userId != store.userId) TextButton(onClick = { selectedSocialStory = item; socialReplyDraft = ""; scope.launch { try { socialStoryLikes = api.storyReaction(item.id) } catch (_: Exception) { } } }) { Text("Ответить в личку", color = Accent) }
                                            }
                                        }
                                    }
                                }
                                Text("Фотографии в профиле", color = MainText, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
                                if (socialPhotos.isEmpty()) Text("Ваши фотографии будут храниться в профиле, пока вы сами их не удалите.", color = SecondaryText, fontSize = 12.sp)
                                socialPhotos.forEach { item ->
                                    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(16.dp)).background(Surface1).padding(10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            AsyncImage(model = item.mediaUrl, contentDescription = "Открыть фотографию профиля", modifier = Modifier.size(76.dp).clip(RoundedCornerShape(12.dp)).clickable { mediaViewerUri = Uri.parse(item.mediaUrl); mediaViewerType = "image" }, contentScale = ContentScale.Crop)
                                            Column(Modifier.weight(1f).padding(start = 10.dp)) { Text(item.caption.ifBlank { "Фотография" }, color = MainText, fontWeight = FontWeight.SemiBold) }
                                            TextButton(onClick = { scope.launch { try { api.deleteSocialMedia(item, false); socialPhotos = socialPhotos.filterNot { it.id == item.id } } catch (e: Exception) { error = e.message ?: "Не удалось удалить фото" } } }) { Text("Удалить", color = Danger) }
                                        }
                                        TextButton(onClick = { selectedSocialPhoto = item; socialCommentDraft = ""; scope.launch { socialInteractionBusy = true; try { socialPhotoLikes = api.profilePhotoReaction(item.id); socialPhotoComments = api.profilePhotoComments(item.id) } catch (e: Exception) { error = e.message ?: "Не удалось загрузить комментарии" } finally { socialInteractionBusy = false } } }) { Text("♥  Лайк и комментарии", color = Accent) }
                                    }
                                }
                            }
                        }
                        if (homeTab == "search") {
                        Column(
                            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        ) {
                        Text("Найти людей", color = MainText, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 5.dp))
                        Text("По имени или отображаемому имени", color = SecondaryText, fontSize = 13.sp, modifier = Modifier.padding(bottom = 14.dp))
                        OutlinedTextField(
                            value = search, onValueChange = { search = it; users = emptyList() },
                            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Например, Алексей") },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = SecondaryText) },
                            trailingIcon = { if (search.isNotBlank()) IconButton(onClick = { search = ""; users = emptyList() }) { Text("×", color = SecondaryText, fontSize = 22.sp) } },
                            singleLine = true, shape = RoundedCornerShape(18.dp), colors = authFieldColors(),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                if (search.length >= 2) scope.launch { searching = true; try { users = api.findUsers(search) } catch (e: Exception) { error = e.message ?: "Поиск недоступен" }; searching = false }
                            })
                        )
                        Button(
                            onClick = { scope.launch { searching = true; error = ""; try { users = api.findUsers(search) } catch (e: Exception) { error = e.message ?: "Поиск недоступен" }; searching = false } },
                            enabled = search.length >= 2 && !searching,
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(48.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) { Text(if (searching) "Ищем…" else "Найти человека") }
                        if (searching) {
                            Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = Accent, strokeWidth = 2.dp)
                                Text("Ищем людей…", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(start = 9.dp))
                            }
                        }
                        if (users.isNotEmpty()) {
                            Text("Результаты поиска", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
                            users.forEach { user ->
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface1).clickable(
                                        enabled = openingDirectUserId == null
                                    ) {
                                        if (openingDirectUserId != null) return@clickable
                                        openingDirectUserId = user.id
                                        scope.launch {
                                            error = ""
                                            try {
                                                // The RPC is idempotent for a user pair; refresh the list and
                                                // reuse the canonical chat instead of adding a duplicate locally.
                                                val id = api.createDirect(user.id)
                                                val refreshedChats = api.chats()
                                                chats = refreshedChats
                                                val chat = refreshedChats.firstOrNull { it.id == id }
                                                    ?: ChatItem(id, user.displayName, "direct", null, avatar = user.avatar, peerUserId = user.id)
                                                if (refreshedChats.none { it.id == id }) chats = refreshedChats + chat
                                                openChat(chat)
                                                homeTab = "chats"
                                            } catch (e: Exception) {
                                                error = e.message ?: "Не удалось открыть чат"
                                            } finally {
                                                openingDirectUserId = null
                                            }
                                        }
                                    }.padding(vertical = 11.dp, horizontal = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Avatar(user.displayName, user.avatar)
                                    Text(user.displayName, color = MainText, modifier = Modifier.padding(start = 12.dp).weight(1f))
                                    Text(
                                        if (openingDirectUserId == user.id) "Открываем…" else "Написать",
                                        color = if (openingDirectUserId == null || openingDirectUserId == user.id) Accent else SecondaryText,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                        }
                        }
                        if (homeTab == "chats") {
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf("all" to "Все", "unread" to "Непрочитанные", "favorites" to "Избранное", "archive" to "Архив").forEach { (key, label) ->
                                val active = chatListFilter == key
                                Box(Modifier.clip(RoundedCornerShape(13.dp)).background(if (active) Surface2 else Color.Transparent)
                                    .border(1.dp, if (active) Surface2 else SecondaryText.copy(alpha = 0.72f), RoundedCornerShape(13.dp))
                                    .clickable { chatListFilter = key }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Text(label, color = if (active) MainText else SecondaryText, fontSize = 14.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Сортировка", color = SecondaryText, fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp))
                            Box {
                                TextButton(onClick = { chatSortMenuExpanded = true }) {
                                    Text(
                                        when (chatSortMode) { "name" -> "По имени"; "unread" -> "Непрочитанные"; else -> "По дате" },
                                        color = Accent, fontSize = 12.sp
                                    )
                                    Icon(Icons.Default.ArrowForward, null, tint = Accent, modifier = Modifier.size(14.dp))
                                }
                                DropdownMenu(expanded = chatSortMenuExpanded, onDismissRequest = { chatSortMenuExpanded = false }) {
                                    listOf("date" to "По дате", "name" to "По имени", "unread" to "По непрочитанным").forEach { (key, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = { chatSortMode = key; chatSortMenuExpanded = false }
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { loadChats(refresh = true) }, enabled = !refreshingChats) {
                                Icon(Icons.Default.Refresh, null, tint = SecondaryText, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Обновить", color = SecondaryText, fontSize = 12.sp)
                            }
                        }
                        if (error.isNotBlank()) Text(error, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                        if (visibleChats.isEmpty()) {
                            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(Modifier.size(76.dp).clip(CircleShape).background(Surface2), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.ChatBubbleOutline, null, tint = Accent, modifier = Modifier.size(34.dp))
                                    }
                                    Text(if (busy) "Загружаем чаты…" else if (chatFilter.isNotBlank()) "Ничего не найдено" else "Здесь пока тихо", color = MainText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
                                    Text(if (chatFilter.isNotBlank()) "Попробуйте изменить запрос" else "Откройте вкладку «Пользователи», чтобы найти собеседника", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                    if (chatFilter.isBlank() && !busy) {
                                        TextButton(onClick = { homeTab = "search" }) { Text("Найти собеседника") }
                                    }
                                }
                            }
                        } else {
                            PullToRefreshBox(
                                isRefreshing = refreshingChats,
                                onRefresh = { loadChats(refresh = true) },
                                modifier = Modifier.weight(1f)
                            ) {
                            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
                                items(visibleChats, key = { it.id }) { chat ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(vertical = 1.dp)
                                            .pointerInput(chat.id, chat.archivedAt, chat.pinnedAt, chatListFilter) {
                                                val swipeThreshold = 64.dp.toPx()
                                                awaitEachGesture {
                                                    var dragDistance = 0f
                                                    val down = awaitFirstDown(
                                                        requireUnconsumed = false
                                                    )
                                                    val horizontalStart = awaitHorizontalTouchSlopOrCancellation(
                                                        pointerId = down.id
                                                    ) { change, overSlop ->
                                                        dragDistance += overSlop
                                                        change.consume()
                                                    }
                                                    if (horizontalStart != null) {
                                                        horizontalDrag(
                                                            pointerId = horizontalStart.id
                                                        ) { change ->
                                                            dragDistance = (dragDistance + (change.position.x - change.previousPosition.x))
                                                                .coerceIn(-size.width.toFloat(), size.width.toFloat())
                                                            change.consume()
                                                        }
                                                        val completedDrag = dragDistance
                                                        if (kotlin.math.abs(completedDrag) >= swipeThreshold) {
                                                            scope.launch {
                                                                try {
                                                                    when {
                                                                        chatListFilter == "archive" && completedDrag > 0f ->
                                                                            api.setConversationArchived(chat.id, false)
                                                                        completedDrag < 0f ->
                                                                            api.setConversationArchived(chat.id, true)
                                                                        else ->
                                                                            api.setConversationPinned(chat.id, chat.pinnedAt == null)
                                                                    }
                                                                    loadChats()
                                                                } catch (e: Exception) {
                                                                    error = e.message ?: "Не удалось выполнить действие свайпа"
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { openChat(chat) }
                                            .padding(start = 2.dp, end = 2.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ChatListAvatar(chat.title, chat.avatar, chat.kind == "group", chat.unreadCount > 0, chat.peerOnline)
                                        Column(Modifier.weight(1f).padding(start = 12.dp, end = 5.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(chat.title, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, modifier = Modifier.weight(1f))
                                                if (chat.pinnedAt != null) Text("Закреплён", color = Accent, fontSize = 10.sp, modifier = Modifier.padding(end = 6.dp))
                                                if (chat.mutedUntil?.let { runCatching { java.time.Instant.parse(it).isAfter(java.time.Instant.now()) }.getOrDefault(false) } == true) {
                                                    Icon(Icons.Default.VolumeOff, contentDescription = "Без звука", tint = SecondaryText, modifier = Modifier.size(14.dp).padding(end = 4.dp))
                                                }
                                                if (chat.updated != null) {
                                                    Text(chatTimeLabel(chat.updated), color = if (chat.unreadCount > 0) Accent else SecondaryText, fontSize = 11.sp)
                                                }
                                            }
                                            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(chatPreviews[chat.id] ?: if (chat.title == "⭐ Избранное") "Личные заметки и сохранённые сообщения" else if (chat.kind == "group") "Групповой чат" else "Начните общение", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1)
                                                if (chat.unreadCount > 0) {
                                                    Box(Modifier.clip(CircleShape).background(Accent).defaultMinSize(minWidth = 22.dp).padding(horizontal = 7.dp, vertical = 3.dp), contentAlignment = Alignment.Center) {
                                                        Text(chat.unreadCount.coerceAtMost(99).toString(), color = Bg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                        IconButton(onClick = {
                                            if (favoriteChatIds.contains(chat.id)) favoriteChatIds.remove(chat.id) else favoriteChatIds.add(chat.id)
                                            context.getSharedPreferences("nexura_chat_prefs_${store.userId.orEmpty()}", 0)
                                                .edit().putStringSet("favorite_chat_ids", favoriteChatIds.toSet()).apply()
                                        }) {
                                            Icon(
                                                if (favoriteChatIds.contains(chat.id)) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = if (favoriteChatIds.contains(chat.id)) "Убрать из избранного" else "В избранное",
                                                tint = if (favoriteChatIds.contains(chat.id)) Accent else SecondaryText
                                            )
                                        }
                                    }
                                    if (chat.id != visibleChats.lastOrNull()?.id) {
                                        Divider(
                                            color = Surface2.copy(alpha = 0.62f),
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(start = 66.dp, end = 12.dp)
                                        )
                                    }
                                }
                            }
                            }
                        }
                        }
                        AudioMiniPlayer()
                        NexuraBottomBar(
                            selected = homeTab,
                            profileSelected = homeTab == "profile",
                            onSelect = { tab ->
                                if (tab == "settings") {
                                    settingsOpen = true
                                    scope.launch {
                                        try {
                                            val p = api.myProfile()
                                            profileName = p.displayName; profileUsername = p.username; usernameDraft = p.username
                                            profileAvatar = p.avatar.ifBlank { "🙂" }; profileBio = p.bio; profileAge = p.age?.toString().orEmpty()
                                            profileBannerUrl = p.bannerUrl; bannerPhotoUri = null
                                            val privacy = api.privacySettings()
                                            showOnlineStatus = privacy.showOnlineStatus; readReceiptsEnabled = privacy.readReceiptsEnabled
                                            blockedUsers = api.blockedUsers(); ownE2eeDevices = api.ownE2eeDevices()
                                        } catch (e: Exception) { error = e.message ?: "Не удалось загрузить настройки" }
                                    }
                                } else { homeTab = tab; settingsOpen = false }
                                createGroupOpen = false
                            },
                            onProfile = {
                                settingsOpen = false; homeTab = "profile"
                                error = ""; notice = ""
                                scope.launch {
                                    try { val p = api.myProfile(); profileName = p.displayName; profileEmail = api.currentUserEmail(); profileUsername = p.username; usernameDraft = p.username; profileAvatar = p.avatar.ifBlank { "🙂" }; profileBio = p.bio; profileAge = p.age?.toString().orEmpty(); profileBannerUrl = p.bannerUrl; socialPhotos = api.profilePhotos(store.userId.orEmpty()); socialStories = api.activeStories().filter { it.userId == store.userId } }
                                    catch (e: Exception) { error = e.message ?: "Не удалось загрузить профиль" }
                                }
                            }
                        )
                    }
                }
                else -> {
                    if (forwardingTarget != null) {
                        val sourceMessage = forwardingTarget!!
                        val destinations = chats.filter {
                            it.id != selected?.id &&
                                (forwardingSearch.isBlank() || it.title.contains(forwardingSearch, ignoreCase = true))
                        }
                        AlertDialog(
                            onDismissRequest = {
                                if (!forwardingBusy) {
                                    forwardingTarget = null
                                    forwardingSelectedChatIds = emptySet()
                                }
                            },
                            title = { Text(if (forwardingBusy) "Пересылаем…" else "Переслать сообщение") },
                            text = {
                                Column(Modifier.fillMaxWidth().heightIn(max = 430.dp)) {
                                    Text(
                                        if (sourceMessage.messageType == "media")
                                            "Вложение будет расшифровано только на этом устройстве и отдельно зашифровано для каждого выбранного чата."
                                        else "Сообщение будет заново зашифровано для каждого выбранного чата.",
                                        color = SecondaryText, fontSize = 12.sp
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = forwardingSearch,
                                        onValueChange = { forwardingSearch = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        placeholder = { Text("Найти чат") },
                                        leadingIcon = { Icon(Icons.Default.Search, null) }
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                                        destinations.forEach { destination ->
                                            val checked = destination.id in forwardingSelectedChatIds
                                            Row(
                                                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                                    .clickable(enabled = !forwardingBusy) {
                                                        forwardingSelectedChatIds =
                                                            if (checked) forwardingSelectedChatIds - destination.id
                                                            else forwardingSelectedChatIds + destination.id
                                                    }.padding(horizontal = 8.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                ChatListAvatar(destination.title, destination.avatar, destination.kind == "group", destination.unreadCount > 0)
                                                Column(Modifier.weight(1f).padding(start = 11.dp)) {
                                                    Text(destination.title, color = MainText, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                                    Text(if (destination.kind == "group") "Группа" else "Личный чат", color = SecondaryText, fontSize = 11.sp)
                                                }
                                                Checkbox(
                                                    checked = checked,
                                                    onCheckedChange = { value ->
                                                        forwardingSelectedChatIds =
                                                            if (value) forwardingSelectedChatIds + destination.id
                                                            else forwardingSelectedChatIds - destination.id
                                                    },
                                                    enabled = !forwardingBusy
                                                )
                                            }
                                        }
                                        if (destinations.isEmpty()) {
                                            Text("Чаты не найдены.", color = SecondaryText, modifier = Modifier.padding(12.dp))
                                        }
                                    }
                                    Text(
                                        "Выбрано: ${forwardingSelectedChatIds.size}",
                                        color = Accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            },
                            confirmButton = {
                                TextButton(
                                    enabled = !forwardingBusy && forwardingSelectedChatIds.isNotEmpty(),
                                    onClick = {
                                        val targets = chats.filter { it.id in forwardingSelectedChatIds }
                                        forwardingBusy = true
                                        scope.launch {
                                            var sentCount = 0
                                            try {
                                                val client = e2eeClient ?: throw IOException("Ключ E2EE ещё не готов")
                                                targets.forEach { destination ->
                                                    if (sourceMessage.messageType == "media") {
                                                        if (sourceMessage.mediaMimeType.isNullOrBlank() ||
                                                            sourceMessage.mediaFileName.isNullOrBlank() ||
                                                            sourceMessage.mediaKind !in setOf("image", "video", "audio", "file")) {
                                                            throw IOException("Не хватает проверенных данных о вложении для безопасной пересылки")
                                                        }
                                                        val sourceUri = Uri.parse(sourceMessage.content)
                                                        if (sourceUri.scheme != "file" || sourceUri.path.isNullOrBlank()) {
                                                            throw IOException("Локальная расшифрованная копия вложения недоступна")
                                                        }
                                                        val sourceFile = File(sourceUri.path!!)
                                                        if (!sourceFile.isFile || sourceFile.length() !in 1..E2eeMediaCrypto.MAX_PLAINTEXT_BYTES) {
                                                            throw IOException("Файл вложения отсутствует или превышает лимит 24 МБ")
                                                        }
                                                        val encrypted = withContext(Dispatchers.IO) {
                                                            E2eeMediaCrypto.encryptUri(
                                                                context.contentResolver, sourceUri, context.cacheDir,
                                                                sourceMessage.mediaMimeType, sourceMessage.mediaFileName
                                                            )
                                                        }
                                                        if (destination.kind == "direct") {
                                                            api.sendEncryptedMediaMessage(destination.id, client, encrypted, sourceMessage.mediaCaption.orEmpty())
                                                        } else {
                                                            api.sendEncryptedGroupMediaMessage(destination.id, client, encrypted, sourceMessage.mediaCaption.orEmpty())
                                                        }
                                                    } else {
                                                        dispatchSecureMessage(
                                                            destination, UUID.randomUUID().toString(),
                                                            sourceMessage.content, null, java.time.Instant.now().toString()
                                                        )
                                                    }
                                                    sentCount++
                                                }
                                                forwardingTarget = null
                                                forwardingSelectedChatIds = emptySet()
                                                notice = "Сообщение отправлено в выбранные чаты: $sentCount"
                                            } catch (e: Exception) {
                                                error = e.message ?: "Не удалось переслать сообщение"
                                            } finally {
                                                forwardingBusy = false
                                            }
                                        }
                                    }
                                ) { Text("Переслать (${forwardingSelectedChatIds.size})") }
                            },
                            dismissButton = {
                                TextButton(
                                    enabled = !forwardingBusy,
                                    onClick = {
                                        forwardingTarget = null
                                        forwardingSelectedChatIds = emptySet()
                                    }
                                ) { Text("Отмена") }
                            }
                        )
                    }
                    if (editingTarget != null) {
                        AlertDialog(
                            onDismissRequest = { editingTarget = null },
                            title = { Text("Изменить сообщение") },
                            text = { OutlinedTextField(value = editDraft, onValueChange = { editDraft = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 5) },
                            confirmButton = { TextButton(onClick = {
                                val target = editingTarget!!
                                val chat = selected!!
                                scope.launch {
                                    try {
                                        if (target.encrypted) {
                                            val crypto = e2eeClient ?: throw IllegalStateException("Защищённое устройство недоступно")
                                            api.editEncryptedMessage(chat.id, crypto, target.id, editDraft, chat.kind == "group", target.replyToId)
                                        } else {
                                            api.editMessage(target.id, editDraft)
                                        }
                                        messages = api.messages(chat.id, e2eeClient)
                                        messageReactions = api.messageReactions(chat.id)
                                        pinnedMessageId = api.pinnedMessage(chat.id)
                                        editingTarget = null
                                    } catch (e: Exception) { error = e.message ?: "Не удалось изменить сообщение" }
                                }
                            }) { Text("Сохранить") } },
                            dismissButton = { TextButton(onClick = { editingTarget = null }) { Text("Отмена") } }
                        )
                    }
                    val chat = selected!!
                    if (groupManagementOpen && chat.kind == "group") {
                        AlertDialog(
                            onDismissRequest = { if (!groupManagementBusy) groupManagementOpen = false },
                            containerColor = Surface1,
                            title = { Text("Управление группой", color = MainText, fontWeight = FontWeight.Bold) },
                            text = {
                                Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (groupManagerCanEdit) {
                                        Text("Название группы", color = SecondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        OutlinedTextField(
                                            value = groupNameDraft,
                                            onValueChange = { groupNameDraft = it.take(60) },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = authFieldColors()
                                        )
                                        Button(
                                            enabled = !groupManagementBusy && groupNameDraft.trim().length in 2..60 && groupNameDraft.trim() != chat.title,
                                            onClick = {
                                                scope.launch {
                                                    groupManagementBusy = true
                                                    try {
                                                        api.renameGroup(chat.id, groupNameDraft)
                                                        val updated = chat.copy(title = groupNameDraft.trim())
                                                        selected = updated
                                                        chats = chats.map { if (it.id == chat.id) updated else it }
                                                        notice = "Название группы обновлено"
                                                    } catch (e: Exception) { error = e.message ?: "Не удалось изменить название группы" }
                                                    finally { groupManagementBusy = false }
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) { Text("Сохранить название") }
                                        HorizontalDivider(color = Surface2)
                                        Text("Добавить участников", color = MainText, fontWeight = FontWeight.SemiBold)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(
                                                value = groupSearchDraft,
                                                onValueChange = { groupSearchDraft = it; groupSearchResults = emptyList() },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                placeholder = { Text("Имя или username") },
                                                shape = RoundedCornerShape(14.dp),
                                                colors = authFieldColors()
                                            )
                                            IconButton(
                                                enabled = groupSearchDraft.trim().length >= 2 && !groupManagementBusy,
                                                onClick = {
                                                    scope.launch {
                                                        groupManagementBusy = true
                                                        try { groupSearchResults = api.findUsers(groupSearchDraft).filter { user -> groupMembers.none { it.userId == user.id } } }
                                                        catch (e: Exception) { error = e.message ?: "Не удалось найти пользователей" }
                                                        finally { groupManagementBusy = false }
                                                    }
                                                }
                                            ) { Icon(Icons.Default.Search, "Найти", tint = Accent) }
                                        }
                                        groupSearchResults.forEach { person ->
                                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Avatar(person.displayName, person.avatar)
                                                Text(person.displayName, color = MainText, modifier = Modifier.weight(1f).padding(start = 9.dp), fontSize = 13.sp)
                                                TextButton(
                                                    enabled = !groupManagementBusy && groupMembers.size < 50,
                                                    onClick = {
                                                        scope.launch {
                                                            groupManagementBusy = true
                                                            try {
                                                                api.addGroupMember(chat.id, person.id)
                                                                groupMembers = api.groupMembers(chat.id)
                                                                groupSearchResults = groupSearchResults.filterNot { it.id == person.id }
                                                                notice = "Участник добавлен"
                                                            } catch (e: Exception) { error = e.message ?: "Не удалось добавить участника" }
                                                            finally { groupManagementBusy = false }
                                                        }
                                                    }
                                                ) { Text("Добавить") }
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = Surface2)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Участники", color = MainText, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Text("${groupMembers.size}/50", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    if (groupManagementBusy && groupMembers.isEmpty()) {
                                        CircularProgressIndicator(color = Accent, modifier = Modifier.size(22.dp))
                                    } else groupMembers.forEach { member ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Avatar(member.displayName, member.avatar)
                                            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                                                Text(member.displayName + if (member.userId == store.userId) " (вы)" else "", color = MainText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                                Text(
                                                    when (member.role) { "owner" -> "Владелец"; "admin" -> "Администратор"; else -> "Участник" },
                                                    color = if (member.role == "admin" || member.role == "owner") Accent else SecondaryText,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            if (groupManagerCanEdit && member.role != "owner") {
                                                TextButton(
                                                    enabled = !groupManagementBusy,
                                                    onClick = {
                                                        scope.launch {
                                                            groupManagementBusy = true
                                                            try {
                                                                api.setGroupMemberRole(chat.id, member.userId, if (member.role == "admin") "member" else "admin")
                                                                groupMembers = api.groupMembers(chat.id)
                                                            } catch (e: Exception) { error = e.message ?: "Не удалось изменить роль" }
                                                            finally { groupManagementBusy = false }
                                                        }
                                                    }
                                                ) { Text(if (member.role == "admin") "Снять админа" else "Админ") }
                                                if (member.userId != store.userId) TextButton(
                                                    enabled = !groupManagementBusy,
                                                    onClick = { memberToRemove = member }
                                                ) { Text("Удалить", color = Danger) }
                                            }
                                        }
                                    }
                                    if (groupManagementBusy) Text("Сохраняем изменения…", color = SecondaryText, fontSize = 11.sp)
                                }
                            },
                            confirmButton = { TextButton(onClick = { groupManagementOpen = false }) { Text("Готово") } }
                        )
                    }
                    if (memberToRemove != null) {
                        val targetMember = memberToRemove!!
                        AlertDialog(
                            onDismissRequest = { if (!groupManagementBusy) memberToRemove = null },
                            containerColor = Surface1,
                            title = { Text("Удалить участника?", color = MainText) },
                            text = { Text("Участник «${targetMember.displayName}» больше не сможет читать новые сообщения группы.", color = SecondaryText) },
                            confirmButton = {
                                TextButton(enabled = !groupManagementBusy, onClick = {
                                    scope.launch {
                                        groupManagementBusy = true
                                        try {
                                            api.removeGroupMember(chat.id, targetMember.userId)
                                            groupMembers = api.groupMembers(chat.id)
                                            memberToRemove = null
                                            notice = "Участник удалён из группы"
                                        } catch (e: Exception) { error = e.message ?: "Не удалось удалить участника" }
                                        finally { groupManagementBusy = false }
                                    }
                                }) { Text("Удалить", color = Danger) }
                            },
                            dismissButton = { TextButton(onClick = { memberToRemove = null }, enabled = !groupManagementBusy) { Text("Отмена") } }
                        )
                    }
                    if (showMuteChatDialog) {
                        AlertDialog(
                            onDismissRequest = { if (!savingChatMute) showMuteChatDialog = false },
                            containerColor = Surface1,
                            title = { Text("Отключить уведомления", color = MainText, fontWeight = FontWeight.Bold) },
                            text = { Text("Выбери, как долго не получать push из этого чата. Остальные чаты продолжат присылать уведомления.", color = SecondaryText) },
                            confirmButton = {
                                Column(horizontalAlignment = Alignment.End) {
                                    TextButton(enabled = !savingChatMute, onClick = { changeCurrentChatMute(60L * 60L * 1000L) }) { Text("На 1 час") }
                                    TextButton(enabled = !savingChatMute, onClick = { changeCurrentChatMute(8L * 60L * 60L * 1000L) }) { Text("На 8 часов") }
                                    TextButton(enabled = !savingChatMute, onClick = { changeCurrentChatMute(48L * 60L * 60L * 1000L) }) { Text("На 2 дня") }
                                    TextButton(enabled = !savingChatMute, onClick = { changeCurrentChatMute(Long.MAX_VALUE) }) { Text("Навсегда") }
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showMuteChatDialog = false }, enabled = !savingChatMute) { Text("Отмена") }
                            }
                        )
                    }
                    if (showChatModeDialog) {
                        AlertDialog(
                            onDismissRequest = { if (!changingChatMode) showChatModeDialog = false },
                            containerColor = Surface1,
                            title = { Text("Режим переписки", color = MainText, fontWeight = FontWeight.Bold) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ChatBubbleOutline, null, tint = Accent)
                                        Column(Modifier.padding(start = 10.dp)) {
                                            Text("Облачный чат", color = MainText, fontWeight = FontWeight.SemiBold)
                                            Text("История синхронизируется через сервер и доступна на ваших устройствах. Это не сквозное E2EE.", color = SecondaryText, fontSize = 12.sp)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Lock, null, tint = Success)
                                        Column(Modifier.padding(start = 10.dp)) {
                                            Text("Секретный чат", color = MainText, fontWeight = FontWeight.SemiBold)
                                            Text("Новые сообщения шифруются между устройствами. Доступность истории зависит от ключей устройств.", color = SecondaryText, fontSize = 12.sp)
                                        }
                                    }
                                    Text("Старые сообщения сохраняют прежний способ хранения и шифрования. Режим меняется для всех участников чата.", color = SecondaryText, fontSize = 11.sp)
                                }
                            },
                            confirmButton = {
                                TextButton(enabled = !changingChatMode, onClick = {
                                    val nextMode = if (chat.chatMode == "cloud") "secret" else "cloud"
                                    changingChatMode = true
                                    scope.launch {
                                        try {
                                            api.updateConversationChatMode(chat.id, nextMode)
                                            val updated = ChatItem(chat.id, chat.title, chat.kind, chat.updated, chat.unreadCount, chat.avatar, chat.peerUserId, nextMode)
                                            selected = updated
                                            chats = chats.map { if (it.id == updated.id) updated else it }
                                            showChatModeDialog = false
                                            notice = if (nextMode == "secret") "Включён секретный режим. Новые сообщения будут E2EE." else "Включён облачный режим. Новые сообщения будут синхронизироваться через сервер."
                                        } catch (e: Exception) {
                                            error = e.message ?: "Не удалось изменить режим. Изменять его может создатель чата."
                                        } finally { changingChatMode = false }
                                    }
                                }) {
                                    Text(if (changingChatMode) "Сохраняем…" else "Переключить на " + if (chat.chatMode == "cloud") "секретный" else "облачный")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showChatModeDialog = false }, enabled = !changingChatMode) { Text("Закрыть") }
                            }
                        )
                    }
                    if (chatThemeOpen) {
                        val wallpaperOptions = listOf(
                            Triple("midnight", "Полночь", Color(0xFF100C1D)), Triple("circuit", "Схема", Color(0xFF0D1720)), Triple("orbit", "Орбита", Color(0xFF101526)),
                            Triple("forest", "Тайга", Color(0xFF101D1A)), Triple("ocean", "Глубина", Color(0xFF0D1C27)), Triple("rain", "Дождь", Color(0xFF171C27)),
                            Triple("mono", "Графит", Color(0xFF17191F)), Triple("bloom", "Сакура", Color(0xFF211923)), Triple("ember", "Жар", Color(0xFF241815)),
                            Triple("geometry", "Контур", Color(0xFF171725)), Triple("pixel", "Пиксель", Color(0xFF151B25)), Triple("tide", "Прилив", Color(0xFF101F25))
                        )
                        val bubbleOptions = listOf("Фиолетовый" to Color(0xFF6945C7), "Лавандовый" to Color(0xFF7657B8), "Синий" to Color(0xFF304B83), "Голубой" to Color(0xFF245C78), "Изумрудный" to Color(0xFF23634F), "Розовый" to Color(0xFF79445F), "Графит" to Color(0xFF414B59))
                        AlertDialog(
                            onDismissRequest = { chatThemeOpen = false },
                            containerColor = Surface1,
                            title = { Text("Оформление чата", color = MainText, fontWeight = FontWeight.Bold) },
                            text = {
                                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text("Фон переписки", color = MainText, fontWeight = FontWeight.SemiBold)
                                    OutlinedButton(onClick = { chatWallpaperPicker.launch(arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Default.Image, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(if (chatWallpaperImage != null) "Изменить свои обои" else "Выбрать фото из галереи")
                                    }
                                    if (chatWallpaperImage != null) {
                                        AsyncImage(model = chatWallpaperImage, contentDescription = "Предпросмотр обоев чата", modifier = Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        wallpaperOptions.chunked(3).forEach { themes ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                themes.forEach { (wallpaperId, label, color) ->
                                                    Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).border(1.dp, if (chatWallpaperId == wallpaperId) Accent else Surface2, RoundedCornerShape(10.dp)).clickable {
                                                        chatWallpaperId = wallpaperId
                                                        chatWallpaperImage = null
                                                        chatWallpaperColor = color
                                                        selected?.id?.let { id -> context.getSharedPreferences("nexura_chat_prefs_" + store.userId.orEmpty(), Context.MODE_PRIVATE).edit().remove("wallpaper_image_" + id).putString("wallpaper_pattern_" + id, wallpaperId).putInt("wallpaper_" + id, color.toArgb()).apply() }
                                                    }.padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Box(Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(7.dp)).background(color).nexuraWallpaperPattern(wallpaperId), contentAlignment = Alignment.Center) {
                                                            if (chatWallpaperId == wallpaperId) Icon(Icons.Default.Check, "Выбрано", tint = Color.White, modifier = Modifier.size(17.dp))
                                                        }
                                                        Text(label, color = if (chatWallpaperId == wallpaperId) MainText else SecondaryText, fontSize = 10.sp, maxLines = 1, modifier = Modifier.padding(top = 4.dp))
                                                    }
                                                }
                                                repeat(3 - themes.size) { Spacer(Modifier.weight(1f)) }
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = Surface2)
                                    Text("Цвет ваших сообщений", color = MainText, fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                                        bubbleOptions.forEach { (label, color) ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(54.dp).clickable {
                                                chatBubbleColor = color
                                                selected?.id?.let { id -> context.getSharedPreferences("nexura_chat_prefs_${store.userId.orEmpty()}", Context.MODE_PRIVATE).edit().putInt("bubble_$id", color.toArgb()).apply() }
                                            }) {
                                                Box(Modifier.size(38.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
                                                    if (chatBubbleColor == color) Icon(Icons.Default.Check, "Выбрано", tint = Color.White, modifier = Modifier.size(17.dp))
                                                }
                                                Text(label, color = SecondaryText, fontSize = 9.sp, maxLines = 1)
                                            }
                                        }
                                    }
                                    Text("Настройки сохраняются только для этого чата и не меняют оформление у собеседника.", color = SecondaryText, fontSize = 11.sp)
                                }
                            },
                            confirmButton = { TextButton(onClick = { chatThemeOpen = false }) { Text("Готово") } },
                            dismissButton = { TextButton(onClick = {
                                chatWallpaperColor = Color(0xFF100C1D)
                                chatWallpaperId = "midnight"
                                chatWallpaperImage = null
                                chatBubbleColor = Color(0xFF304B83)
                                selected?.id?.let { id -> context.getSharedPreferences("nexura_chat_prefs_${store.userId.orEmpty()}", Context.MODE_PRIVATE).edit().remove("wallpaper_$id").remove("wallpaper_pattern_$id").remove("wallpaper_image_$id").remove("bubble_$id").apply() }
                            }) { Text("Сбросить") } }
                        )
                    }
                    if (chatGallery != null) {
                        Dialog(onDismissRequest = { chatGallery = null }) {
                            Surface(shape = RoundedCornerShape(22.dp), color = Surface1, modifier = Modifier.fillMaxWidth().fillMaxHeight(0.82f)) {
                                Column(Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Медиа чата", color = MainText, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { chatGallery = null }) { Icon(Icons.Default.Close, "Закрыть", tint = SecondaryText) }
                                    }
                                    Text("Все вложения и ссылки в одном месте", color = SecondaryText, fontSize = 12.sp)
                                    Spacer(Modifier.height(10.dp))
                                    val allGalleryItems = chatGallery.orEmpty()
                                    val galleryCategories = listOf("Все", "Фото", "Видео", "Голосовые", "Файлы", "Ссылки")
                                    val galleryItems = allGalleryItems.filter { item ->
                                        val isLink = item.mediaKind == null && Regex("https?://[^\\s<>]+", RegexOption.IGNORE_CASE).containsMatchIn(item.content)
                                        when (galleryCategory) {
                                            "Фото" -> item.mediaKind == "image"
                                            "Видео" -> item.mediaKind == "video"
                                            "Голосовые" -> item.mediaKind == "audio"
                                            "Файлы" -> item.mediaKind == "file" || item.messageType == "file"
                                            "Ссылки" -> isLink
                                            else -> item.mediaKind in setOf("image", "video", "audio", "file") || item.messageType == "file" || isLink
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                                        items(galleryCategories) { category ->
                                            FilterChip(
                                                selected = galleryCategory == category,
                                                onClick = { galleryCategory = category },
                                                label = { Text(category, fontSize = 12.sp) }
                                            )
                                        }
                                    }
                                    if (galleryItems.isEmpty()) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(if (allGalleryItems.isEmpty()) "В этом чате пока нет вложений" else "В этой категории пока пусто", color = SecondaryText)
                                        }
                                    } else {
                                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(galleryItems, key = { it.id }) { item ->
                                                val linkUrl = if (item.mediaKind == null) Regex("https?://[^\\s<>]+", RegexOption.IGNORE_CASE).find(item.content)?.value else null
                                                Row(
                                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface2)
                                                        .clickable {
                                                            when (item.mediaKind) {
                                                                "video", "image" -> {
                                                                    mediaViewerUri = Uri.parse(item.content)
                                                                    mediaViewerType = item.mediaKind ?: "image"
                                                                     mediaViewerItems = (chatGallery ?: messages).filter { it.mediaKind == "image" || it.mediaKind == "video" }
                                                                     mediaViewerIndex = mediaViewerItems.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                                                                    chatGallery = null
                                                                }
                                                                "audio" -> {
                                                                    chatGallery = null
                                                                    chatSearchOpen = false
                                                                    chatSearchQuery = ""
                                                                    scrollToMessageId = item.id
                                                                    scope.launch {
                                                                        try {
                                                                            if (messages.none { it.id == item.id }) {
                                                                                messages = (messages + api.messages(chat.id, e2eeClient, beforeCreatedAt = item.createdAt)).distinctBy { it.id }.sortedBy { it.createdAt }
                                                                            }
                                                                        } catch (e: Exception) { error = e.message ?: "Не удалось открыть сообщение" }
                                                                    }
                                                                }
                                                                "file" -> {
                                                                    try {
                                                                        val local = File(Uri.parse(item.content).path ?: throw IOException("Файл недоступен"))
                                                                        val contentUri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", local)
                                                                        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(contentUri, item.mediaMimeType ?: "*/*")
                                                                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                                        context.startActivity(intent)
                                                                    } catch (e: Exception) {
                                                                        notice = "Не найдено приложение для открытия файла или файл недоступен"
                                                                    }
                                                                }
                                                                else -> if (item.messageType == "file" && item.content.startsWith("http")) {
                                                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.content))) }
                                                                } else if (linkUrl != null) runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(linkUrl))) }
                                                            }
                                                        }.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    when (item.mediaKind) {
                                                        "image" -> AsyncImage(model = item.content, contentDescription = "Фото", modifier = Modifier.size(58.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                                                        "video" -> Box(Modifier.size(58.dp).clip(RoundedCornerShape(8.dp)).background(Color.Black), contentAlignment = Alignment.Center) { Icon(Icons.Default.PlayArrow, "Видео", tint = Color.White) }
                                                        "audio" -> Box(Modifier.size(58.dp).clip(RoundedCornerShape(8.dp)).background(Surface1), contentAlignment = Alignment.Center) { Icon(Icons.Default.Mic, "Голосовое", tint = Accent) }
                                                        "file" -> Box(Modifier.size(58.dp).clip(RoundedCornerShape(8.dp)).background(Surface1), contentAlignment = Alignment.Center) { Icon(Icons.Default.Description, "Документ", tint = Accent) }
                                                        else -> Box(Modifier.size(58.dp).clip(RoundedCornerShape(8.dp)).background(Surface1), contentAlignment = Alignment.Center) {
                                                            Icon(if (item.messageType == "file") Icons.Default.Description else Icons.Default.Link, if (item.messageType == "file") "Документ" else "Ссылка", tint = Accent)
                                                        }
                                                    }
                                                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                                        Text(when(item.mediaKind) { "audio" -> "Голосовое сообщение"; "video" -> "Видео"; "image" -> "Фотография"; "file" -> item.mediaFileName ?: "Документ"; else -> if (item.messageType == "file") "Документ" else "Ссылка" }, color = MainText, fontWeight = FontWeight.Medium, maxLines = 1)
                                                        Text(linkUrl ?: item.mediaCaption ?: messageTimeLabel(item.createdAt), color = SecondaryText, fontSize = 12.sp, maxLines = 2)
                                                    }
                                                    IconButton(onClick = {
                                                        chatGallery = null
                                                        chatSearchOpen = false
                                                        chatSearchQuery = ""
                                                        scrollToMessageId = item.id
                                                        scope.launch {
                                                            try {
                                                                if (messages.none { it.id == item.id }) {
                                                                    messages = (messages + api.messages(chat.id, e2eeClient, beforeCreatedAt = item.createdAt)).distinctBy { it.id }.sortedBy { it.createdAt }
                                                                }
                                                            } catch (e: Exception) { error = e.message ?: "Не удалось открыть сообщение" }
                                                        }
                                                    }) { Icon(Icons.Default.ArrowForward, "Перейти к сообщению", tint = SecondaryText) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    
                    if (trustCandidate != null && trustPeerId != null) {
                        val remote = trustCandidate!!
                        val client = e2eeClient
                        val ownBundle = runCatching { JSONObject(client?.ensureDevice() ?: "{}") }.getOrNull()
                        val ownCurve = ownBundle?.optString("curve25519").orEmpty()
                        val ownEd = ownBundle?.optString("ed25519").orEmpty()
                        val sharedFingerprint = if (client != null && ownCurve.isNotBlank() && ownEd.isNotBlank()) {
                            runCatching {
                                client.conversationFingerprint(
                                    ownCurve, ownEd, remote.curve25519Key, remote.ed25519Key
                                )
                            }.getOrElse { "Недоступен" }
                        } else "Недоступен"
                        val remoteFingerprint = client?.deviceFingerprint(remote.curve25519Key, remote.ed25519Key) ?: "Недоступен"
                        val ownFingerprint = if (ownCurve.isNotBlank() && ownEd.isNotBlank()) {
                            client?.deviceFingerprint(ownCurve, ownEd) ?: "Недоступен"
                        } else "Недоступен"
                        AlertDialog(
                            onDismissRequest = { trustCandidate = null; trustPeerId = null; groupTrustQueue = emptyList() },
                            title = { Text("Проверка устройства") },
                            text = {
                                Column {
                                    Text("Этот общий код безопасности должен полностью совпадать у вас и собеседника в одном и том же чате. Сверьте его лично или по видеосвязи. Если код отличается — не подтверждайте устройство.")
                                    Text("ОБЩИЙ КОД ЧАТА", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 14.dp))
                                    Text(sharedFingerprint, color = Accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        if (groupTrustQueue.isNotEmpty()) "Устройство участника: ${trustPeerId}" else "Отпечаток устройства собеседника",
                                        color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp)
                                    )
                                    Text(remoteFingerprint, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text("Отпечаток вашего устройства", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                                    Text(ownFingerprint, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    try {
                                        client ?: throw IllegalStateException("Ключ устройства не готов")
                                        client.trustRemoteDevice(trustPeerId!!, remote.deviceId, remote.curve25519Key, remote.ed25519Key)
                                        notice = "Устройство подтверждено. Сообщения этому ключу будут шифроваться."
                                        if (groupTrustQueue.isNotEmpty()) {
                                            val remaining = groupTrustQueue.drop(1)
                                            groupTrustQueue = remaining
                                            if (remaining.isNotEmpty()) {
                                                trustPeerId = remaining.first().first
                                                trustCandidate = remaining.first().second
                                            } else {
                                                trustCandidate = null
                                                trustPeerId = null
                                                notice = "Все устройства участников группы подтверждены"
                                            }
                                        } else {
                                            trustCandidate = null
                                            trustPeerId = null
                                        }
                                    } catch (e: Exception) { error = e.message ?: "Не удалось сохранить доверие" }
                                }) { Text("Я сверил отпечаток") }
                            },
                            dismissButton = {
                                TextButton(onClick = { trustCandidate = null; trustPeerId = null; groupTrustQueue = emptyList() }) { Text("Отмена") }
                            }
                        )
                    }
                    confirmBlockProfile?.let { profile ->
                        AlertDialog(
                            onDismissRequest = { confirmBlockProfile = null },
                            title = { Text("Заблокировать пользователя?") },
                            text = { Text("${profile.displayName} не сможет писать вам в личном чате. Вы также не сможете отправлять ему сообщения, а существующая переписка будет скрыта.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    confirmBlockProfile = null
                                    scope.launch {
                                        try {
                                            api.blockUser(profile.id)
                                            viewedProfile = null
                                            viewedPresence = null
                                            selected = null
                                            messages = emptyList()
                                            chats = api.chats()
                                            notice = "Пользователь заблокирован."
                                        } catch (e: Exception) { error = e.message ?: "Не удалось заблокировать пользователя" }
                                    }
                                }) { Text("Заблокировать", color = Danger) }
                            },
                            dismissButton = { TextButton(onClick = { confirmBlockProfile = null }) { Text("Отмена") } }
                        )
                    }
                    viewedProfile?.let { profile ->
                        PeerProfileDialog(
                            profile = profile,
                            presence = viewedPresence,
                            stories = viewedProfileStories,
                            photos = viewedProfilePhotos,
                            chatMedia = profileMedia,
                            loading = loadingProfile,
                            onClose = { viewedProfile = null; profileMedia = emptyList() },
                            onBlock = { confirmBlockProfile = profile },
                            onOpenSocialMedia = { mediaViewerUri = Uri.parse(it.mediaUrl); mediaViewerType = it.mediaType },
                            onOpenChatMedia = { item ->
                                mediaViewerUri = Uri.parse(item.content)
                                mediaViewerType = if (item.mediaKind == "video") "video" else "image"
                                mediaViewerItems = messages.filter { it.mediaKind == "image" || it.mediaKind == "video" }
                                mediaViewerIndex = mediaViewerItems.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                            }
                        )
                    }
                    // Keep the chat viewport below the status bar and resize it above the keyboard.
                    // The message area takes the remaining height; the composer stays at the bottom.
                    Box(
                        Modifier.fillMaxSize()
                            .statusBarsPadding()
                            // Edge-to-edge keeps the app content behind system bars. Consume the IME
                            // inset here so the whole chat viewport (including the composer) moves
                            // above the keyboard. Compose inset consumption prevents double padding.
                            .navigationBarsPadding()
                            .imePadding()
                    ) {
                        Column(Modifier.fillMaxSize()) {
                        Row(
                            Modifier.fillMaxWidth().background(Surface1).border(1.dp, Surface2.copy(alpha = 0.72f)).padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selected = null; peerReadReceiptAt = null; messages = emptyList(); replyTarget = null; loadChats() }) {
                                Icon(Icons.Default.ArrowBack, "Назад к чатам", tint = MainText)
                            }
                            if (chat.kind == "group") {
                                ChatListAvatar(chat.title, chat.avatar, true, false)
                            } else {
                                Box(Modifier.clickable {
                                    val peerId = chat.peerUserId
                                    if (peerId != null) {
                                        loadingProfile = true
                                        scope.launch {
                                            try {
                                                viewedProfile = api.userProfile(peerId)
                                                viewedPresence = api.userPresence(peerId)
                                                profileMedia = api.messages(chat.id, e2eeClient, mediaOnly = true)
                                                viewedProfilePhotos = api.profilePhotos(peerId)
                                                viewedProfileStories = api.activeStories().filter { it.userId == peerId }
                                            } catch (e: Exception) { error = e.message ?: "Не удалось открыть профиль" }
                                            finally { loadingProfile = false }
                                        }
                                    } else error = "Не удалось определить собеседника"
                                }) { ChatListAvatar(chat.title, chat.avatar, false, false) }
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp).clickable(enabled = chat.kind == "direct") {
                                val peerId = chat.peerUserId
                                if (peerId != null) {
                                    loadingProfile = true
                                    scope.launch {
                                        try {
                                            viewedProfile = api.userProfile(peerId)
                                                viewedPresence = api.userPresence(peerId)
                                            profileMedia = api.messages(chat.id, e2eeClient, mediaOnly = true)
                                                viewedProfilePhotos = api.profilePhotos(peerId)
                                                viewedProfileStories = api.activeStories().filter { it.userId == peerId }
                                        } catch (e: Exception) { error = e.message ?: "Не удалось открыть профиль" }
                                        finally { loadingProfile = false }
                                    }
                                }
                            }) {
                                Text(chat.title + if (currentChatMuted) "  · без звука" else "", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1)
                                val presence = chatPresence?.takeIf { it.isVisible }
                                Text(
                                    when {
                                        chat.title == "⭐ Избранное" -> "Личное пространство · видно только вам"
                                        chat.kind == "group" -> "Групповой чат"
                                        presence?.isOnline == true -> "● В сети"
                                        presence?.lastSeenAt != null -> "Был(а) в ${messageTimeLabel(presence.lastSeenAt)}"
                                        else -> "Личная переписка"
                                    },
                                    color = if (presence?.isOnline == true) Success else SecondaryText,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            Box {
                                IconButton(onClick = { showChatOptionsMenu = true }) {
                                    Icon(Icons.Default.MoreVert, "Действия чата", tint = SecondaryText)
                                }
                                DropdownMenu(
                                    expanded = showChatOptionsMenu,
                                    onDismissRequest = { showChatOptionsMenu = false },
                                    modifier = Modifier.background(Surface1)
                                ) {
                                    if (chat.title != "⭐ Избранное") {
                                        DropdownMenuItem(
                                            text = { Text(if (currentChatMuted) "Включить уведомления" else "Отключить уведомления") },
                                            leadingIcon = { Icon(Icons.Default.Notifications, null, tint = if (currentChatMuted) Success else SecondaryText) },
                                            onClick = {
                                                showChatOptionsMenu = false
                                                if (currentChatMuted) changeCurrentChatMute(null) else showMuteChatDialog = true
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(if (chat.chatMode == "secret") "Переключить на облачный чат" else "Переключить на секретный чат") },
                                        leadingIcon = { Icon(if (chat.chatMode == "secret") Icons.Default.ChatBubbleOutline else Icons.Default.Lock, null) },
                                        onClick = { showChatOptionsMenu = false; showChatModeDialog = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Оформление чата") },
                                        leadingIcon = { Icon(Icons.Default.Palette, null) },
                                        onClick = {
                                            showChatOptionsMenu = false
                                            chatThemeOpen = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Поиск по переписке") },
                                        leadingIcon = { Icon(Icons.Default.Search, null) },
                                        onClick = { showChatOptionsMenu = false; chatSearchOpen = !chatSearchOpen; if (!chatSearchOpen) chatSearchQuery = "" }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Медиа и ссылки") },
                                        leadingIcon = { Icon(Icons.Default.Image, null) },
                                        onClick = {
                                            showChatOptionsMenu = false
                                            scope.launch {
                                                try {
                                                    val media = api.messages(chat.id, e2eeClient, mediaOnly = true)
                                                    val recentLinks = api.messages(chat.id, e2eeClient).filter {
                                                        it.messageType == "text" && Regex("https?://[^\\s<>]+", RegexOption.IGNORE_CASE).containsMatchIn(it.content)
                                                    }
                                                    chatGallery = (media + recentLinks).distinctBy { it.id }.sortedByDescending { it.createdAt }
                                                } catch (e: Exception) { error = e.message ?: "Не удалось загрузить галерею чата" }
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Проверить устройства") },
                                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                                        onClick = {
                                            showChatOptionsMenu = false
                                            scope.launch {
                                                try {
                                                    val client = e2eeClient ?: throw IllegalStateException("Ключ E2EE ещё не готов")
                                                    if (chat.kind == "direct") {
                                                        val peerId = api.directPeerUserId(chat.id)
                                                        val devices = api.activeE2eeDevices(peerId)
                                                        if (devices.isEmpty()) throw IllegalStateException("У собеседника пока нет активных устройств Nexura.")
                                                        trustPeerId = peerId
                                                        trustCandidate = devices.first()
                                                    } else {
                                                        val ownDeviceId = client.deviceId()
                                                        val members = api.groupMemberIds(chat.id)
                                                        val queue = members.flatMap { memberId ->
                                                            val devices = api.activeE2eeDevices(memberId).filterNot { memberId == store.userId && it.deviceId == ownDeviceId }
                                                            if (devices.isEmpty() && memberId != store.userId) throw IllegalStateException("У участника $memberId пока нет активного E2EE-устройства")
                                                            devices.map { memberId to it }
                                                        }.filter { (memberId, device) ->
                                                            !client.isRemoteDeviceTrusted(memberId, device.deviceId, device.curve25519Key, device.ed25519Key)
                                                        }
                                                        if (queue.isEmpty()) {
                                                            notice = "Все активные устройства участников уже подтверждены"
                                                        } else {
                                                            groupTrustQueue = queue
                                                            trustPeerId = queue.first().first
                                                            trustCandidate = queue.first().second
                                                        }
                                                    }
                                                } catch (e: Exception) { error = e.message ?: "Не удалось получить ключи устройств" }
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Обновить чат") },
                                        leadingIcon = { Icon(Icons.Default.Refresh, null) },
                                        onClick = {
                                            showChatOptionsMenu = false
                                            scope.launch {
                                                try {
                                                    messages = api.messages(chat.id, e2eeClient)
                                                    messageReactions = api.messageReactions(chat.id)
                                                    pinnedMessageId = api.pinnedMessage(chat.id)
                                                    canManagePins = api.canManageConversation(chat.id)
                                                } catch (e: Exception) { error = e.message ?: "Не удалось обновить чат" }
                                            }
                                        }
                                    )
                                    if (chat.kind == "group" && chat.title != "⭐ Избранное") {
                                        DropdownMenuItem(
                                            text = { Text("Участники и настройки группы") },
                                            leadingIcon = { Icon(Icons.Default.GroupAdd, null, tint = Accent) },
                                            onClick = {
                                                showChatOptionsMenu = false
                                                groupNameDraft = chat.title
                                                groupSearchDraft = ""
                                                groupSearchResults = emptyList()
                                                groupManagementOpen = true
                                                groupManagerCanEdit = false
                                                scope.launch {
                                                    groupManagementBusy = true
                                                    try {
                                                        groupMembers = api.groupMembers(chat.id)
                                                        groupManagerCanEdit = api.canManageConversation(chat.id)
                                                    } catch (e: Exception) { error = e.message ?: "Не удалось загрузить участников группы" }
                                                    finally { groupManagementBusy = false }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (chatSearchOpen) {
                            OutlinedTextField(
                                value = chatSearchQuery,
                                onValueChange = { chatSearchQuery = it },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                placeholder = { Text("Найти сообщение в этом чате") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Search, null) },
                                trailingIcon = {
                                    if (chatSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = { chatSearchQuery = "" }) {
                                            Icon(Icons.Default.Close, "Очистить поиск")
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MainText,
                                    unfocusedTextColor = MainText,
                                    focusedBorderColor = Accent,
                                    unfocusedBorderColor = Surface2
                                )
                            )
                        }
                        if (pinnedMessageId != null) {
                            val pinned = messages.firstOrNull { it.id == pinnedMessageId }
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(10.dp)).background(Surface2).padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("📌", fontSize = 16.sp)
                                Column(Modifier.weight(1f).padding(start = 8.dp).clickable(enabled = pinnedMessageId != null) {
                                    val targetId = pinnedMessageId ?: return@clickable
                                    scope.launch {
                                        try {
                                            chatSearchQuery = ""
                                            val target = api.messages(chat.id, e2eeClient, targetMessageId = targetId).firstOrNull()
                                                ?: throw IOException("Закреплённое сообщение больше недоступно")
                                            // Load the closest page on each side of the pinned row.
                                            val before = api.messages(
                                                chat.id, e2eeClient,
                                                beforeCreatedAt = target.createdAt,
                                                beforeMessageId = target.id,
                                                pageSize = 30
                                            )
                                            val after = api.messages(
                                                chat.id, e2eeClient,
                                                afterCreatedAt = target.createdAt,
                                                afterMessageId = target.id,
                                                pageSize = 30,
                                                ascending = true
                                            )
                                            messages = (before + target + after).distinctBy { it.id }
                                                .sortedWith(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                                            hasMoreMessages = before.size >= 30
                                            scrollToMessageId = target.id
                                        } catch (e: Exception) { error = e.message ?: "Не удалось перейти к закреплённому сообщению" }
                                    }
                                }) {
                                    Text("Закреплённое сообщение", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(pinned?.content?.take(90) ?: "Нажмите, чтобы перейти к сообщению", color = MainText, fontSize = 12.sp, maxLines = 1)
                                }
                                if (canManagePins) {
                                    TextButton(onClick = {
                                        scope.launch {
                                            try {
                                                api.setPinnedMessage(chat.id, null)
                                                pinnedMessageId = null
                                            } catch (e: Exception) { error = e.message ?: "Не удалось открепить" }
                                        }
                                    }) { Text("Снять", color = Accent) }
                                }
                            }
                        }
                        HorizontalDivider(color = Surface2)
                        val visibleMessages = remember(messages, chatSearchQuery) {
                            if (chatSearchQuery.isBlank()) messages
                            else messages.filter { it.content.contains(chatSearchQuery.trim(), ignoreCase = true) }
                        }
                        if (messages.isEmpty()) {
                            Box(
                                Modifier.weight(1f).fillMaxWidth()
                                    .background(chatWallpaperColor)
                                    .then(if (chatWallpaperImage != null) Modifier.paint(rememberAsyncImagePainter(chatWallpaperImage), contentScale = ContentScale.Crop) else Modifier.nexuraWallpaperPattern(chatWallpaperId)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    Modifier.padding(horizontal = 28.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Surface2.copy(alpha = 0.78f))
                                        .border(1.dp, Accent.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                                        .padding(horizontal = 30.dp, vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Здесь пусто", color = MainText, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.height(34.dp))
                                    Text("Напишите сообщение", color = MainText, fontSize = 17.sp, textAlign = TextAlign.Center)
                                    Spacer(Modifier.height(18.dp))
                                    Text("👋", fontSize = 28.sp)
                                }
                            }
                            // The composer is part of the chat layout, not the message list.
                            // Keep it visible even when the conversation has no messages yet.
                            Row(
                                Modifier.fillMaxWidth().navigationBarsPadding()
                                    .background(Surface1).padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = draft,
                                    onValueChange = { draft = it; chatDrafts[chat.id] = it },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp, max = 96.dp),
                                    placeholder = { Text("Сообщение", color = SecondaryText) },
                                    minLines = 1,
                                    maxLines = 3,
                                    shape = RoundedCornerShape(24.dp),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = {
                                        val text = draft.trim()
                                        if (text.isNotEmpty()) sendSecureMessage(chat, text, replyTarget?.id)
                                    }),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = MainText, unfocusedTextColor = MainText,
                                        cursorColor = Accent, focusedContainerColor = Surface2,
                                        unfocusedContainerColor = Surface2,
                                        focusedBorderColor = Accent, unfocusedBorderColor = Surface2
                                    )
                                )
                                IconButton(
                                    onClick = { val text = draft.trim(); if (text.isNotEmpty()) sendSecureMessage(chat, text, replyTarget?.id) },
                                    enabled = draft.isNotBlank(),
                                    modifier = Modifier.size(48.dp)
                                ) { Icon(Icons.Default.Send, "Отправить сообщение", tint = if (draft.isNotBlank()) Accent else SecondaryText) }
                            }
                        } else {
                            if (visibleMessages.isEmpty()) {
                                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text("Ничего не найдено", color = SecondaryText, fontSize = 13.sp)
                                }
                            } else {
                                val messageListState = rememberLazyListState()
                                var suppressNextAutoScroll by remember(chat.id) { mutableStateOf(false) }
                                var initialScrollCompleted by remember(chat.id) { mutableStateOf(false) }
                                LaunchedEffect(chat.id, messageListState) {
                                    snapshotFlow { messageListState.firstVisibleItemIndex to messageListState.isScrollInProgress }
                                        .collect { (firstVisibleIndex, scrolling) ->
                                            if (initialScrollCompleted && scrolling && firstVisibleIndex <= 1 && hasMoreMessages && !loadingOlderMessages && chatSearchQuery.isBlank()) {
                                                val cursor = messages.minWithOrNull(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                                                if (cursor != null) {
                                                    loadingOlderMessages = true
                                                    try {
                                                        val anchorIndex = messageListState.firstVisibleItemIndex
                                                        val anchorOffset = messageListState.firstVisibleItemScrollOffset
                                                        val older = api.messages(
                                                            chat.id, e2eeClient,
                                                            beforeCreatedAt = cursor.createdAt,
                                                            beforeMessageId = cursor.id,
                                                            pageSize = 30
                                                        )
                                                        if (selected?.id == chat.id) {
                                                            val knownIds = messages.asSequence().map { it.id }.toHashSet()
                                                            val additions = older.filterNot { it.id in knownIds }
                                                            hasMoreMessages = older.size >= 30 && additions.isNotEmpty()
                                                            if (additions.isNotEmpty()) {
                                                                suppressNextAutoScroll = true
                                                                messages = (additions + messages).distinctBy { it.id }
                                                                    .sortedWith(compareBy<MessageItem> { it.createdAt }.thenBy { it.id })
                                                                withContext(Dispatchers.IO) {
                                                                    localCache.saveMessages(store.userId.orEmpty(), chat.id, messages)
                                                                }
                                                                withFrameNanos { }
                                                                messageListState.scrollToItem(anchorIndex + additions.size, anchorOffset)
                                                            }
                                                        }
                                                    } catch (e: Exception) {
                                                        error = e.message ?: "Не удалось загрузить предыдущие сообщения"
                                                    } finally {
                                                        loadingOlderMessages = false
                                                    }
                                                }
                                            }
                                        }
                                }
                                LaunchedEffect(chat.id, visibleMessages.size, chatSearchQuery, scrollToMessageId) {
                                    val requestedTarget = scrollToMessageId
                                    if (suppressNextAutoScroll && requestedTarget == null) {
                                        suppressNextAutoScroll = false
                                    } else if (visibleMessages.isNotEmpty()) {
                                        if (suppressNextAutoScroll) suppressNextAutoScroll = false
                                        val targetIndex = requestedTarget?.let { id -> visibleMessages.indexOfFirst { it.id == id } } ?: -1
                                        // Never fall back to the newest message during an explicit jump.
                                        if (requestedTarget != null && targetIndex < 0) return@LaunchedEffect
                                        val destination = if (targetIndex >= 0) targetIndex else visibleMessages.lastIndex
                                        if (lowRamDevice) messageListState.scrollToItem(destination)
                                        else messageListState.animateScrollToItem(destination)
                                        if (targetIndex >= 0) {
                                            // Clearing the request changes this effect's key. Suppress
                                            // that follow-up pass so it does not jump back to newest.
                                            suppressNextAutoScroll = true
                                            scrollToMessageId = null
                                        }
                                        initialScrollCompleted = true
                                    }
                                }
                                LazyColumn(
                                    state = messageListState,
                                    modifier = Modifier.weight(1f).fillMaxWidth().background(chatWallpaperColor).then(if (chatWallpaperImage != null) Modifier.paint(rememberAsyncImagePainter(chatWallpaperImage), contentScale = ContentScale.Crop) else Modifier.nexuraWallpaperPattern(chatWallpaperId)),
                                    contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
                                    itemsIndexed(visibleMessages, key = { _, message -> message.id }, contentType = { _, message -> message.messageType }) { index, msg ->
                                    val mine = msg.senderId == store.userId
                                    if (index == 0 || messageDateKey(visibleMessages[index - 1].createdAt) != messageDateKey(msg.createdAt)) {
                                        Row(
                                            Modifier.fillMaxWidth().padding(top = 13.dp, bottom = 9.dp),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                messageDateLabel(msg.createdAt),
                                                color = Color(0xFFD8D1E4),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.clip(RoundedCornerShape(14.dp))
                                                    .background(Color(0xCC211A35))
                                                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                    val isRead = mine && chat.kind == "direct" && peerReadReceiptAt?.let { it >= msg.createdAt } == true
                                    var swipeDragOffset by remember(msg.id) { mutableStateOf(0f) }
                                    val swipeTranslation by animateFloatAsState(
                                        targetValue = swipeDragOffset,
                                        animationSpec = if (motionEnabled) spring(dampingRatio = 0.78f, stiffness = 520f) else snap(),
                                        label = "message-swipe-reply"
                                    )
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 3.dp)
                                            .pointerInput(msg.id) {
                                                var horizontalDrag = 0f
                                                detectHorizontalDragGestures(
                                                    onHorizontalDrag = { change, dragAmount ->
                                                        horizontalDrag += dragAmount
                                                        swipeDragOffset = (swipeDragOffset + dragAmount).coerceIn(0f, 88.dp.toPx())
                                                        change.consume()
                                                    },
                                                    onDragEnd = {
                                                        if (horizontalDrag >= 64.dp.toPx()) {
                                                            replyTarget = msg
                                                            reactionPickerFor = null
                                                        }
                                                        horizontalDrag = 0f
                                                        swipeDragOffset = 0f
                                                    },
                                                    onDragCancel = {
                                                        horizontalDrag = 0f
                                                        swipeDragOffset = 0f
                                                    }
                                                )
                                            },
                                        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
                                    ) {
                                        Column(Modifier.widthIn(max = 330.dp).graphicsLayer { translationX = swipeTranslation }) {
                                        Column(
                                            Modifier.clip(RoundedCornerShape(
                                                topStart = 20.dp, topEnd = 20.dp,
                                                bottomStart = if (mine) 20.dp else 6.dp,
                                                bottomEnd = if (mine) 6.dp else 20.dp
                                            )).background(if (mine) chatBubbleColor else Color(0xFF211A35))
                                                .then(if (motionEnabled) Modifier.animateContentSize(animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f)) else Modifier)
                                                .combinedClickable(
                                                    onClick = { reactionPickerFor = null; openMessageMenu = null },
                                                    onLongClick = { openMessageMenu = null; reactionPickerFor = msg.id }
                                                )
                                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                        ) {
                                            if (msg.encrypted) {
                                                Text("🔒 Зашифровано E2EE", color = Success, fontSize = 10.sp, modifier = Modifier.padding(bottom = 4.dp))
                                            } else if (msg.securityWarning) {
                                                Text("⚠ Защита не подтверждена", color = Color(0xFFFFC56E), fontSize = 10.sp, modifier = Modifier.padding(bottom = 4.dp))
                                            }
                                            if (msg.replyToId != null) {
                                                val parent = messages.firstOrNull { it.id == msg.replyToId }
                                                Row(
                                                    Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                                        .clip(RoundedCornerShape(9.dp))
                                                        .background(Surface1.copy(alpha = 0.88f))
                                                        .clickable { if (parent != null) scrollToMessageId = parent.id }
                                                        .padding(horizontal = 9.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(Modifier.width(3.dp).height(30.dp).clip(RoundedCornerShape(2.dp)).background(Accent))
                                                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                                                        Text("Ответ на сообщение", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                                        Text(parent?.content?.take(85) ?: "Исходное сообщение", color = SecondaryText, fontSize = 11.sp, maxLines = 2)
                                                    }
                                                }
                                            }
                                            if (msg.messageType == "call" && msg.encrypted) {
                                                val call = runCatching { org.json.JSONObject(msg.content) }.getOrNull()
                                                val outgoing = call?.optString("direction") == "outgoing"
                                                val duration = call?.optLong("duration_seconds", 0L) ?: 0L
                                                val minutes = duration / 60L
                                                val seconds = duration % 60L
                                                val result = call?.optString("result").orEmpty()
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF253C56)), contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Default.Call, null, tint = Color.White)
                                                    }
                                                    Column {
                                                        Text(
                                                            (if (outgoing) "Исходящий " else "Входящий ") + "аудиозвонок",
                                                            color = MainText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                                                        )
                                                        Text(
                                                            (if (result == "completed") "Разговор · " else "Без соединения · ") + String.format("%02d:%02d", minutes, seconds),
                                                            color = SecondaryText, fontSize = 12.sp
                                                        )
                                                    }
                                                }
                                            } else if (msg.messageType == "media" && msg.encrypted) {
                                                val mediaUri = Uri.parse(msg.content)
                                                if (msg.mediaKind == "audio") {
                                                    AudioMessagePlayer(mediaUri, msg.mediaCaption, msg.mediaFileName, msg.mediaMimeType, msg.id)
                                                } else if (msg.mediaKind == "video") {
                                                    VideoThumbnail(
                                                        uri = mediaUri,
                                                        modifier = Modifier.width(230.dp).height(150.dp),
                                                        onClick = { mediaViewerUri = mediaUri; mediaViewerType = "video"; mediaViewerItems = messages.filter { it.messageType == "media" && it.encrypted && (it.mediaKind == "image" || it.mediaKind == "video") }; mediaViewerIndex = mediaViewerItems.indexOfFirst { it.id == msg.id }.coerceAtLeast(0) }
                                                    )
                                                    msg.mediaCaption?.takeIf { it.isNotBlank() }?.let {
                                                        Text(it, color = MainText, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                                                    }
                                                } else if (msg.mediaKind == "file") {
                                                    Row(
                                                        Modifier.width(250.dp).clip(RoundedCornerShape(16.dp))
                                                            .background(Brush.linearGradient(listOf(Color(0xFF29203E), Surface2)))
                                                            .border(1.dp, Accent.copy(alpha = 0.20f), RoundedCornerShape(16.dp))
                                                            .clickable {
                                                                try {
                                                                    val contentUri = if (mediaUri.scheme == "content") {
                                                                        mediaUri
                                                                    } else {
                                                                        val local = File(mediaUri.path ?: throw IOException("Файл недоступен"))
                                                                        androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", local)
                                                                    }
                                                                    context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(contentUri, msg.mediaMimeType ?: "*/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                                                                } catch (_: Exception) { notice = "Не удалось открыть документ. Установите приложение для этого формата." }
                                                            }.padding(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            Modifier.size(46.dp).clip(RoundedCornerShape(13.dp))
                                                                .background(Brush.linearGradient(listOf(Accent.copy(alpha = 0.24f), Accent2.copy(alpha = 0.12f)))),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(Icons.Default.Description, "Документ", tint = Accent, modifier = Modifier.size(26.dp))
                                                        }
                                                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                                                            Text(msg.mediaFileName ?: "Документ", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2)
                                                            Text(msg.mediaMimeType ?: "ФАЙЛ · E2EE", color = SecondaryText, fontSize = 10.sp, maxLines = 1, modifier = Modifier.padding(top = 3.dp))
                                                            Text("Нажмите, чтобы открыть", color = Accent, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
                                                        }
                                                    }
                                                    msg.mediaCaption?.takeIf { it.isNotBlank() }?.let {
                                                        Text(it, color = MainText, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                                                    }
                                                } else {
                                                    AsyncImage(
                                                        model = mediaUri,
                                                        contentDescription = "Фото",
                                                        modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp, max = 320.dp).clip(RoundedCornerShape(12.dp))
                                                            .clickable { mediaViewerUri = mediaUri; mediaViewerType = "image"; mediaViewerItems = messages.filter { it.messageType == "media" && it.encrypted && (it.mediaKind == "image" || it.mediaKind == "video") }; mediaViewerIndex = mediaViewerItems.indexOfFirst { it.id == msg.id }.coerceAtLeast(0) },
                                                        contentScale = ContentScale.Crop
                                                    )
                                                    msg.mediaCaption?.takeIf { it.isNotBlank() }?.let {
                                                        Text(it, color = MainText, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                                                    }
                                                }
                                            } else if (msg.messageType == "image") {
                                                AsyncImage(model = msg.content, contentDescription = "Изображение", modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp, max = 320.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                                            } else {
                                                Text(msg.content, color = MainText, fontSize = 15.sp, lineHeight = 21.sp)
                                            }
                                            Row(
                                                Modifier.align(Alignment.End).padding(top = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                if (msg.editedAt != null) Text("изменено · ", color = Color(0xFFB7C4D9), fontSize = 10.sp)
                                                Text(messageTimeLabel(msg.createdAt), color = Color(0xFFB7C4D9), fontSize = 10.sp)
                                                if (mine) {
                                                    when (messageDelivery[msg.id]) {
                                                        "sending" -> Text("◷", color = Color(0xFFB7C4D9), fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp))
                                                        "pending" -> Text("В очереди · авто", color = Color(0xFFB7C4D9), fontSize = 10.sp, modifier = Modifier.padding(start = 5.dp))
                                                        "failed" -> Text(
                                                            "Не отправлено · Повторить",
                                                            color = Danger,
                                                            fontSize = 10.sp,
                                                            modifier = Modifier.padding(start = 5.dp).clickable {
                                                                failedMediaRetries.remove(msg.id)?.let { retry ->
                                                                    messages = messages.filterNot { it.id == msg.id }
                                                                    messageDelivery.remove(msg.id)
                                                                    sendPendingMedia(retry.first, retry.second, retry.third.first, retry.third.second)
                                                                } ?: failedMessageRetries[msg.id]?.let { retry ->
                                                                    dispatchSecureMessage(retry.first, msg.id, retry.second, retry.third)
                                                                }
                                                            }
                                                        )
                                                        "sent" -> if (chat.kind == "direct") Text(
                                                            if (isRead) "✓✓" else "✓",
                                                            color = if (isRead) Accent else Color(0xFFB7C4D9),
                                                            fontSize = 11.sp,
                                                            modifier = Modifier.padding(start = 4.dp)
                                                        )
                                                        else -> if (chat.kind == "direct") Text(
                                                            if (isRead) "✓✓" else "✓",
                                                            color = if (isRead) Accent else Color(0xFFB7C4D9),
                                                            fontSize = 11.sp,
                                                            modifier = Modifier.padding(start = 4.dp)
                                                        )
                                                    }
                                                }
                                                Box {
                                                    IconButton(
                                                        onClick = { openMessageMenu = if (openMessageMenu == msg.id) null else msg.id },
                                                        modifier = Modifier.size(24.dp)
                                                    ) { Icon(Icons.Default.MoreVert, "Действия с сообщением", tint = Color(0xFFB7C4D9), modifier = Modifier.size(15.dp)) }
                                                    DropdownMenu(
                                                        expanded = openMessageMenu == msg.id,
                                                        onDismissRequest = { openMessageMenu = null },
                                                        modifier = Modifier.width(236.dp)
                                                            .background(Surface1)
                                                    ) {
                                                        Text(
                                                            "СООБЩЕНИЕ",
                                                            color = SecondaryText,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            letterSpacing = 1.sp,
                                                            modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 5.dp)
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text("Ответить") },
                                                            leadingIcon = { Text("↩", color = Accent, fontSize = 18.sp) },
                                                            onClick = { replyTarget = msg; openMessageMenu = null }
                                                        )
                                                        if (msg.encrypted && !msg.securityWarning && msg.messageType in setOf("text", "media") && chat.title != "⭐ Избранное") {
                                                            DropdownMenuItem(
                                                                text = { Text("В Избранное") },
                                                                leadingIcon = { Icon(Icons.Default.Star, null, tint = Accent) },
                                                                onClick = {
                                                                    val savedChat = chats.firstOrNull { it.title == "⭐ Избранное" }
                                                                    openMessageMenu = null
                                                                    if (savedChat == null) {
                                                                        error = "Чат «Избранное» ещё не создан. Обновите список чатов."
                                                                    } else {
                                                                        forwardingTarget = msg
                                                                        forwardingSelectedChatIds = setOf(savedChat.id)
                                                                        forwardingSearch = ""
                                                                    }
                                                                }
                                                            )
                                                        }
                                                        if (msg.encrypted && !msg.securityWarning && msg.messageType in setOf("text", "media") && chats.any { it.id != chat.id }) {
                                                            DropdownMenuItem(
                                                                text = { Text("Переслать") },
                                                                leadingIcon = { Icon(Icons.Default.ArrowForward, null, tint = Accent) },
                                                                onClick = {
                                                                    forwardingTarget = msg
                                                                    forwardingSelectedChatIds = emptySet()
                                                                    forwardingSearch = ""
                                                                    openMessageMenu = null
                                                                }
                                                            )
                                                        }
                                                        DropdownMenuItem(
                                                            text = { Text("Копировать текст") },
                                                            leadingIcon = { Text("▣", color = Accent, fontSize = 17.sp) },
                                                            onClick = {
                                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                                clipboard.setPrimaryClip(ClipData.newPlainText("Nexura message", msg.content))
                                                                Toast.makeText(context, "Текст скопирован", Toast.LENGTH_SHORT).show()
                                                                openMessageMenu = null
                                                            }
                                                        )
                                                        if (msg.messageType == "media" && msg.encrypted && !msg.securityWarning) {
                                                            DropdownMenuItem(
                                                                text = { Text("Скачать на устройство") },
                                                                leadingIcon = { Icon(Icons.Default.Download, null, tint = Accent) },
                                                                onClick = {
                                                                    openMessageMenu = null
                                                                    try {
                                                                        val localUri = Uri.parse(msg.content)
                                                                        val localFile = File(localUri.path ?: throw IOException("Файл медиа недоступен"))
                                                                        if (!localFile.exists()) throw IOException("Файл ещё не загружен. Обновите чат и повторите.")
                                                                        pendingDownloadFile = localFile
                                                                        downloadMediaLauncher.launch(msg.mediaFileName?.takeIf { it.isNotBlank() } ?: "Nexura_media")
                                                                    } catch (e: Exception) { error = e.message ?: "Не удалось подготовить файл" }
                                                                }
                                                            )
                                                        }
                                                        HorizontalDivider(color = SecondaryText.copy(alpha = 0.14f))
                                                        Text(
                                                            "РЕАКЦИЯ",
                                                            color = SecondaryText,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            letterSpacing = 1.sp,
                                                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 3.dp)
                                                        )
                                                        Row(
                                                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 4.dp),
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            listOf("❤️", "👍", "😂", "😮", "😢", "🔥").forEach { emoji ->
                                                                AnimatedReactionPickerItem(
                                                                    emoji = emoji,
                                                                    animationEnabled = motionEnabled,
                                                                    durationMs = motionDuration,
                                                                    onClick = {
                                                                        openMessageMenu = null
                                                                        scope.launch {
                                                                            try {
                                                                                api.toggleMessageReaction(chat.id, msg.id, emoji)
                                                                                messageReactions = api.messageReactions(chat.id)
                                                                            } catch (e: Exception) { error = e.message ?: "Не удалось поставить реакцию" }
                                                                        }
                                                                    }
                                                                )
                                                            }
                                                        }
                                                        if (canManagePins) {
                                                            HorizontalDivider(color = SecondaryText.copy(alpha = 0.14f))
                                                            DropdownMenuItem(
                                                                text = { Text(if (pinnedMessageId == msg.id) "Открепить" else "Закрепить в чате") },
                                                                leadingIcon = { Text("⌖", color = Accent, fontSize = 18.sp) },
                                                                onClick = {
                                                                    openMessageMenu = null
                                                                    scope.launch {
                                                                        try {
                                                                            api.setPinnedMessage(chat.id, if (pinnedMessageId == msg.id) null else msg.id)
                                                                            pinnedMessageId = api.pinnedMessage(chat.id)
                                                                        } catch (e: Exception) { error = e.message ?: "Не удалось изменить закрепление" }
                                                                    }
                                                                }
                                                            )
                                                        }
                                                        if (mine && msg.messageType == "text") {
                                                            HorizontalDivider(color = SecondaryText.copy(alpha = 0.14f))
                                                            Text(
                                                                "УПРАВЛЕНИЕ",
                                                                color = SecondaryText,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                letterSpacing = 1.sp,
                                                                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 3.dp)
                                                            )
                                                            if (!msg.securityWarning && (pinnedMessageId != msg.id || canManagePins)) {
                                                                DropdownMenuItem(
                                                                    text = { Text("Изменить") },
                                                                    leadingIcon = { Text("✎", color = Accent, fontSize = 17.sp) },
                                                                    onClick = { editingTarget = msg; editDraft = msg.content; openMessageMenu = null }
                                                                )
                                                            }
                                                            DropdownMenuItem(
                                                                text = { Text("Удалить", color = Danger) },
                                                                leadingIcon = { Text("⌫", color = Danger, fontSize = 17.sp) },
                                                                onClick = {
                                                                    openMessageMenu = null
                                                                    scope.launch {
                                                                        try {
                                                                            api.deleteMessage(msg.id)
                                                                            messages = messages.filterNot { it.id == msg.id }
                                                                            messageReactions = messageReactions - msg.id
                                                                            if (pinnedMessageId == msg.id) pinnedMessageId = null
                                                                        } catch (e: Exception) { error = e.message ?: "Не удалось удалить" }
                                                                    }
                                                                }
                                                            )
                                                        }
                                                    }}
                                                }
                                            }
                                            val reactionsForMessage = messageReactions[msg.id].orEmpty()
                                            AnimatedVisibility(
                                                visible = reactionsForMessage.isNotEmpty(),
                                                enter = if (motionEnabled) fadeIn(tween(motionDuration)) + expandVertically(tween(motionDuration)) + scaleIn(initialScale = 0.96f) else EnterTransition.None,
                                                exit = if (motionEnabled) fadeOut(tween(motionDuration)) + shrinkVertically(tween(motionDuration)) else ExitTransition.None
                                            ) {
                                                Row(
                                                    Modifier.fillMaxWidth()
                                                        .horizontalScroll(rememberScrollState())
                                                        .padding(top = 6.dp)
                                                        .heightIn(min = 32.dp),
                                                    horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    reactionsForMessage.forEach { reaction ->
                                                        AnimatedReactionChip(
                                                            emoji = reaction.emoji,
                                                            count = reaction.count,
                                                            selected = reaction.selectedByMe,
                                                            animationEnabled = motionEnabled,
                                                            durationMs = motionDuration,
                                                            onClick = {
                                                                scope.launch {
                                                                    try {
                                                                        api.toggleMessageReaction(chat.id, msg.id, reaction.emoji)
                                                                        messageReactions = api.messageReactions(chat.id)
                                                                    } catch (e: Exception) {
                                                                        error = e.message ?: "Не удалось изменить реакцию"
                                                                    }
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                            AnimatedVisibility(
                                                visible = reactionPickerFor == msg.id,
                                                enter = if (motionEnabled) fadeIn(tween(motionDuration)) + expandVertically(tween(motionDuration)) else EnterTransition.None,
                                                exit = if (motionEnabled) fadeOut(tween(motionDuration)) + shrinkVertically(tween(motionDuration)) else ExitTransition.None
                                            ) {
                                                Row(
                                                    Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 4.dp)
                                                        .clip(RoundedCornerShape(22.dp))
                                                        .background(Surface1.copy(alpha = 0.96f))
                                                        .border(1.dp, Accent.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                                                        .padding(horizontal = 7.dp, vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    listOf("❤️", "👍", "😂", "😮", "😢", "🔥").forEach { emoji ->
                                                        AnimatedReactionPickerItem(
                                                            emoji = emoji,
                                                            animationEnabled = motionEnabled,
                                                            durationMs = motionDuration,
                                                            onClick = {
                                                                reactionPickerFor = null
                                                                scope.launch {
                                                                    try {
                                                                        api.toggleMessageReaction(chat.id, msg.id, emoji)
                                                                        messageReactions = api.messageReactions(chat.id)
                                                                    } catch (e: Exception) {
                                                                        error = e.message ?: "Не удалось поставить реакцию"
                                                                    }
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                        Column(
                            // Insets are handled once by the chat viewport above, not by this child.
                            Modifier.fillMaxWidth()
                        ) {
                            if (recordingVoice) Text("● Запись голосового сообщения… нажмите ■, чтобы отправить", color = Danger, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 14.dp))
                            if (error.isNotBlank()) Text(error, color = Danger, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 14.dp))
                            Column(
                                Modifier.fillMaxWidth().background(Surface1).padding(horizontal = 10.dp, vertical = 9.dp)
                            ) {
                            if (replyTarget != null) {
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp))
                                        .background(Surface2)
                                        .border(1.dp, Accent.copy(alpha = 0.22f), RoundedCornerShape(13.dp))
                                        .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(Modifier.width(3.dp).height(38.dp).clip(RoundedCornerShape(2.dp)).background(Accent))
                                    Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                                        Text("ОТВЕТ НА СООБЩЕНИЕ", color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                                        Text(replyTarget!!.content.take(90).ifBlank { "Вложение" }, color = MainText, fontSize = 12.sp, maxLines = 2)
                                    }
                                    IconButton(onClick = { replyTarget = null }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Default.Close, "Отменить ответ", tint = SecondaryText, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                            if (pendingMediaUri != null) {
                                Row(
                                    Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                        .clip(RoundedCornerShape(12.dp)).background(Surface2).padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isVideo = context.contentResolver.getType(pendingMediaUri!!)?.startsWith("video/") == true
                                    AsyncImage(
                                        model = pendingMediaUri,
                                        contentDescription = if (isVideo) "Выбранное видео" else "Выбранное фото",
                                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                        Text(if (isVideo) "Видео прикреплено" else "Фото прикреплено", color = MainText, fontSize = 13.sp)
                                        Text("Добавьте подпись или отправьте как есть", color = SecondaryText, fontSize = 11.sp)
                                    }
                                    IconButton(onClick = { pendingMediaUri = null }, modifier = Modifier.size(32.dp)) {
                                        Text("×", color = SecondaryText, fontSize = 22.sp)
                                    }
                                }
                            }
                            var composerActionsExpanded by remember(chat.id) { mutableStateOf(false) }
                            var composerEmojiExpanded by remember(chat.id) { mutableStateOf(false) }
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(horizontal = 9.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(Color(0xFF171326))
                                    .border(1.dp, Color(0xFF302943), RoundedCornerShape(28.dp))
                                    .padding(horizontal = 7.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { composerEmojiExpanded = true },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Default.EmojiEmotions, "Эмодзи", tint = Color(0xFF9BA8BC), modifier = Modifier.size(23.dp))
                                }
                                DropdownMenu(
                                    expanded = composerEmojiExpanded,
                                    onDismissRequest = { composerEmojiExpanded = false },
                                    modifier = Modifier.background(Surface1)
                                ) {
                                    listOf("😀", "😂", "❤️", "👍", "🔥", "👋").forEach { emoji ->
                                        DropdownMenuItem(
                                            text = { Text(emoji, fontSize = 21.sp) },
                                            onClick = {
                                                draft += emoji
                                                chatDrafts[chat.id] = draft
                                                composerEmojiExpanded = false
                                            }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = draft,
                                    onValueChange = {
                                        draft = it
                                        chatDrafts[chat.id] = it
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 42.dp, max = 96.dp),
                                    placeholder = { Text("Сообщение", fontSize = 15.sp, color = Color(0xFF9295A8)) },
                                    minLines = 1,
                                    maxLines = 3,
                                    shape = RoundedCornerShape(22.dp),
                                    textStyle = androidx.compose.ui.text.TextStyle(color = MainText, fontSize = 15.sp, lineHeight = 20.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = MainText, unfocusedTextColor = MainText,
                                        cursorColor = Accent, focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent, disabledContainerColor = Color.Transparent,
                                        focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent,
                                        disabledBorderColor = Color.Transparent,
                                        focusedPlaceholderColor = Color(0xFF9295A8), unfocusedPlaceholderColor = Color(0xFF9295A8)
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = {
                                        val text = draft.trim()
                                        val media = pendingMediaUri
                                        if (media != null && !sendingImage) sendPendingMedia(chat, media, text, replyTarget?.id)
                                        else if (text.isNotEmpty()) sendSecureMessage(chat, text, replyTarget?.id)
                                    })
                                )
                                Box {
                                    IconButton(
                                        onClick = { composerActionsExpanded = true },
                                        enabled = !sendingImage && !recordingVoice,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        if (sendingImage) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Accent)
                                        else Icon(Icons.Default.AttachFile, "Прикрепить файл", tint = Color(0xFF9BA8BC), modifier = Modifier.size(25.dp))
                                    }
                                    DropdownMenu(
                                        expanded = composerActionsExpanded,
                                        onDismissRequest = { composerActionsExpanded = false },
                                        modifier = Modifier.background(Surface1)
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Фото и файлы") },
                                            leadingIcon = { Icon(Icons.Default.AttachFile, null, tint = Accent) },
                                            onClick = { composerActionsExpanded = false; mediaPicker.launch(arrayOf("*/*")) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Отложить отправку") },
                                            leadingIcon = { Icon(Icons.Default.Schedule, null, tint = Accent) },
                                            enabled = draft.isNotBlank() && !recordingVoice,
                                            onClick = { composerActionsExpanded = false; scheduleDraft(chat) }
                                        )
                                    }
                                }
                                val hasOutgoingContent = draft.isNotBlank() || pendingMediaUri != null
                                IconButton(
                                    onClick = {
                                        if (hasOutgoingContent) {
                                            val text = draft.trim()
                                            val media = pendingMediaUri
                                            if (media != null && !sendingImage) sendPendingMedia(chat, media, text, replyTarget?.id)
                                            else if (text.isNotEmpty()) sendSecureMessage(chat, text, replyTarget?.id)
                                        } else if (!recordingVoice) audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        else stopVoiceRecording(chat)
                                    },
                                    enabled = !sendingImage || draft.isNotBlank(),
                                    modifier = Modifier.size(44.dp).clip(CircleShape)
                                        .background(if (hasOutgoingContent || recordingVoice) Accent.copy(alpha = 0.20f) else Color(0xFF302943))
                                ) {
                                    if (sendingImage && draft.isBlank()) CircularProgressIndicator(Modifier.size(18.dp), color = Accent, strokeWidth = 2.dp)
                                    else if (hasOutgoingContent) Icon(Icons.Default.Send, "Отправить", tint = Accent, modifier = Modifier.size(21.dp))
                                    else Icon(
                                        if (recordingVoice) Icons.Default.Stop else Icons.Default.Mic,
                                        if (recordingVoice) "Остановить запись" else "Записать голосовое",
                                        tint = if (recordingVoice) Danger else MainText,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                            }
                        }
                        }
                        }
                    }
                }

                        }

    if (e2eeRecoveryRequired) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Восстановление защищённых чатов") },
            text = {
                Column {
                    Text("Найдена резервная копия ключей этого аккаунта. Введите ключ восстановления, сохранённый при создании копии.")
                    OutlinedTextField(value = recoveryCodeInput, onValueChange = { recoveryCodeInput = it.trim().take(64) },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp), singleLine = true,
                        label = { Text("Ключ восстановления") })
                    if (error.isNotBlank()) Text(error, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                }
            },
            confirmButton = {
                TextButton(enabled = !busy && recoveryCodeInput.isNotBlank(), onClick = {
                    scope.launch {
                        busy = true
                        error = ""
                        try {
                            val uid = store.userId ?: throw IOException("Сессия истекла")
                            val restoredClient = E2eeClient(context.applicationContext, uid)
                            api.restoreE2eeBackup(restoredClient, recoveryCodeInput)
                            val available = api.publishE2eeDevice(restoredClient)
                            e2eeClient = restoredClient
                            e2eeRecoveryRequired = false
                            e2eeStatus = "Ключи восстановлены · $available ключей"
                            recoveryCodeInput = ""
                            notice = "Защищённые ключи восстановлены. История снова доступна."
                        } catch (e: Exception) { error = e.message ?: "Не удалось восстановить ключи" }
                        finally { busy = false }
                    }
                }) { Text(if (busy) "Восстанавливаем…" else "Восстановить") }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = {
                    scope.launch {
                        busy = true
                        error = ""
                        try {
                            val uid = store.userId ?: throw IOException("Сессия истекла")
                            val freshClient = E2eeClient(context.applicationContext, uid)
                            val available = api.publishE2eeDevice(freshClient)
                            api.removeOtherOwnE2eeDevices(freshClient.deviceId())
                            e2eeClient = freshClient
                            e2eeRecoveryRequired = false
                            e2eeStatus = "Создано новое устройство · старые сообщения не расшифруются"
                            notice = "Начато с нового устройства. Старая история без ключа восстановления недоступна."
                        } catch (e: Exception) { error = e.message ?: "Не удалось создать новое устройство" }
                        finally { busy = false }
                    }
                }) { Text("Начать без старой истории") }
            }
        )
    }
    // Social media dialogs must render on every tab, not only inside an open chat.
    if (selectedSocialPhoto != null) {
            val photo = selectedSocialPhoto!!
            AlertDialog(
                onDismissRequest = { if (!socialInteractionBusy) selectedSocialPhoto = null },
                title = { Text("Фотография") },
                text = {
                    Column(Modifier.fillMaxWidth().heightIn(max = 460.dp).verticalScroll(rememberScrollState())) {
                        AsyncImage(model = photo.mediaUrl, contentDescription = "Фотография публикации", modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(RoundedCornerShape(14.dp)).clickable { selectedSocialPhoto = null; mediaViewerUri = Uri.parse(photo.mediaUrl); mediaViewerType = "image" }, contentScale = ContentScale.Crop)
                        if (photo.caption.isNotBlank()) Text(photo.caption, color = MainText, modifier = Modifier.padding(top = 8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(enabled = !socialInteractionBusy, onClick = { scope.launch { socialInteractionBusy = true; try { socialPhotoLikes = api.toggleProfilePhotoLike(photo.id) } catch (e: Exception) { error = e.message ?: "Не удалось поставить лайк" } finally { socialInteractionBusy = false } } }) {
                                Text(if (socialPhotoLikes.likedByMe) "♥  Лайк " + socialPhotoLikes.count else "♡  Лайк " + socialPhotoLikes.count, color = if (socialPhotoLikes.likedByMe) Accent else MainText)
                            }
                            Text("Комментарии · " + socialPhotoComments.size, color = SecondaryText, fontSize = 12.sp)
                        }
                        socialPhotoComments.forEach { comment ->
                            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(10.dp)).background(Surface1).padding(9.dp)) {
                                Text(if (comment.userId == store.userId) "Вы" else "Пользователь", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(comment.content, color = MainText, fontSize = 13.sp)
                            }
                        }
                        if (socialPhotoComments.isEmpty()) Text("Пока нет комментариев. Будьте первым!", color = SecondaryText, fontSize = 12.sp)
                        OutlinedTextField(value = socialCommentDraft, onValueChange = { socialCommentDraft = it.take(1000) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), placeholder = { Text("Написать комментарий…") }, maxLines = 3, shape = RoundedCornerShape(12.dp), colors = authFieldColors())
                    }
                },
                confirmButton = {
                    TextButton(enabled = socialCommentDraft.isNotBlank() && !socialInteractionBusy, onClick = { scope.launch { socialInteractionBusy = true; try { api.addProfilePhotoComment(photo.id, socialCommentDraft); socialCommentDraft = ""; socialPhotoComments = api.profilePhotoComments(photo.id) } catch (e: Exception) { error = e.message ?: "Не удалось отправить комментарий" } finally { socialInteractionBusy = false } } }) { Text("Отправить") }
                },
                dismissButton = { TextButton(onClick = { selectedSocialPhoto = null }) { Text("Закрыть") } }
            )
                        }
    
        if (selectedSocialStory != null) {
            val story = selectedSocialStory!!
            val queue = socialStoryQueue.ifEmpty { listOf(story) }
            val storyIndex = queue.indexOfFirst { it.id == story.id }.coerceAtLeast(0)
            var storyMenuExpanded by remember(story.id) { mutableStateOf(false) }
            var storyProgress by remember(story.id) { mutableStateOf(0f) }
            LaunchedEffect(story.id, story.mediaType) {
                if (story.mediaType != "video") {
                    for (tick in 1..100) {
                        storyProgress = tick / 100f
                        kotlinx.coroutines.delay(50L)
                    }
                    if (storyIndex < queue.lastIndex) {
                        selectedSocialStory = queue[storyIndex + 1]
                        runCatching { socialStoryLikes = api.storyReaction(queue[storyIndex + 1].id) }
                    } else {
                        selectedSocialStory = null
                        socialStoryQueue = emptyList()
                    }
                }
            }
            val author = contactsUsers.firstOrNull { it.id == story.userId }
            val authorName = if (story.userId == store.userId) profileName.ifBlank { "Вы" } else author?.displayName ?: "Пользователь"
            val authorAvatar = if (story.userId == store.userId) profileAvatar else author?.avatar.orEmpty()
            val storyContext = LocalContext.current
            Dialog(onDismissRequest = { if (!socialInteractionBusy) { selectedSocialStory = null; socialStoryQueue = emptyList() } }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
                Box(Modifier.fillMaxSize().background(Color.Black)) {
                    if (story.mediaType == "video") {
                        NexuraVideoPlayer(
                            uri = Uri.parse(story.mediaUrl),
                            initialMuted = storyMuted,
                            externalMuted = storyMuted,
                            storyMode = true,
                            onClose = { selectedSocialStory = null; socialStoryQueue = emptyList() },
                            onEnded = {
                                if (storyIndex < queue.lastIndex) {
                                    val nextStory = queue[storyIndex + 1]
                                    selectedSocialStory = nextStory
                                    scope.launch { runCatching { socialStoryLikes = api.storyReaction(nextStory.id) } }
                                } else {
                                    selectedSocialStory = null
                                    socialStoryQueue = emptyList()
                                }
                            }
                        )
                    } else AsyncImage(model = story.mediaUrl, contentDescription = "История пользователя", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x99000000), Color.Transparent, Color.Transparent, Color(0x99000000)))))
                    Row(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxHeight().clickable {
                            if (storyIndex > 0) { selectedSocialStory = queue[storyIndex - 1]; scope.launch { runCatching { socialStoryLikes = api.storyReaction(queue[storyIndex - 1].id) } } }
                        })
                        Box(Modifier.weight(1f).fillMaxHeight().clickable {
                            if (storyIndex < queue.lastIndex) { selectedSocialStory = queue[storyIndex + 1]; scope.launch { runCatching { socialStoryLikes = api.storyReaction(queue[storyIndex + 1].id) } } }
                            else { selectedSocialStory = null; socialStoryQueue = emptyList() }
                        })
                    }
                    Row(Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 10.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        queue.forEachIndexed { index, _ ->
                            Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.35f))) {
                                val progress = when { index < storyIndex -> 1f; index == storyIndex -> storyProgress; else -> 0f }
                                Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(Color.White))
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(start = 14.dp, end = 8.dp, top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                            if (authorAvatar.startsWith("http")) AsyncImage(model = authorAvatar, contentDescription = "Аватар автора истории", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            else Text(authorAvatar.ifBlank { authorName.take(1) }.take(2), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(authorName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("${messageDateLabel(story.createdAt).lowercase(Locale("ru"))} в ${chatTimeLabel(story.createdAt)}", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
                        }
                        IconButton(onClick = { storyMuted = !storyMuted }) { Icon(if (storyMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp, contentDescription = if (storyMuted) "Звук выключен" else "Звук включён", tint = Color.White) }
                        Box {
                            IconButton(onClick = { storyMenuExpanded = true }) { Icon(Icons.Default.MoreVert, contentDescription = "Меню истории", tint = Color.White) }
                            DropdownMenu(expanded = storyMenuExpanded, onDismissRequest = { storyMenuExpanded = false }) {
                                DropdownMenuItem(text = { Text("Поделиться ссылкой") }, onClick = {
                                    storyMenuExpanded = false
                                    runCatching {
                                        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, story.mediaUrl)
                                        storyContext.startActivity(Intent.createChooser(send, "Поделиться историей"))
                                    }.onFailure { error = it.message ?: "Не удалось поделиться историей" }
                                })
                                if (story.userId == store.userId) {
                                    DropdownMenuItem(text = { Text("Удалить историю", color = Danger) }, onClick = {
                                        storyMenuExpanded = false
                                        scope.launch {
                                            socialInteractionBusy = true
                                            try {
                                                api.deleteSocialMedia(story, true)
                                                socialStories = socialStories.filterNot { it.id == story.id }
                                                socialStoryQueue = socialStoryQueue.filterNot { it.id == story.id }
                                                selectedSocialStory = null
                                            } catch (e: Exception) { error = e.message ?: "Не удалось удалить историю" }
                                            finally { socialInteractionBusy = false }
                                        }
                                    })
                                }
                                DropdownMenuItem(text = { Text("Закрыть") }, onClick = { storyMenuExpanded = false })
                            }
                        }
                    }
                    if (story.caption.isNotBlank()) Text(story.caption, color = Color.White, fontSize = 16.sp, modifier = Modifier.align(Alignment.Center).padding(horizontal = 28.dp).background(Color(0x66000000), RoundedCornerShape(16.dp)).padding(horizontal = 18.dp, vertical = 14.dp))
                    Row(Modifier.align(Alignment.BottomEnd).padding(horizontal = 22.dp, vertical = 22.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        IconButton(onClick = {
                            runCatching { val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, story.mediaUrl); storyContext.startActivity(Intent.createChooser(send, "Поделиться историей")) }
                                .onFailure { error = it.message ?: "Не удалось поделиться историей" }
                        }) { Icon(Icons.Default.Share, contentDescription = "Поделиться историей", tint = Color.White, modifier = Modifier.size(29.dp)) }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            IconButton(enabled = !socialInteractionBusy, onClick = {
                                scope.launch { socialInteractionBusy = true; try { socialStoryLikes = api.toggleStoryLike(story.id) } catch (e: Exception) { error = e.message ?: "Не удалось поставить лайк" } finally { socialInteractionBusy = false } }
                            }) { Icon(if (socialStoryLikes.likedByMe) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Нравится", tint = if (socialStoryLikes.likedByMe) Accent else Color.White, modifier = Modifier.size(30.dp)) }
                            Text("${socialStoryLikes.count}", color = Color.White, fontSize = 15.sp)
                        }
                    }
                }
            }
        }

    // Full-screen Nexura viewer with swipe navigation through the current chat's media.
    if (mediaViewerUri != null) {
        var swipeDistance = 0f
        Dialog(onDismissRequest = { mediaViewerUri = null; mediaViewerItems = emptyList() }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
            Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(mediaViewerItems, mediaViewerIndex) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> swipeDistance += amount },
                    onDragEnd = {
                        if (mediaViewerItems.isNotEmpty() && kotlin.math.abs(swipeDistance) > 70f) {
                            val next = (mediaViewerIndex + if (swipeDistance < 0f) 1 else -1).coerceIn(0, mediaViewerItems.lastIndex)
                            mediaViewerIndex = next
                            val item = mediaViewerItems[next]
                            mediaViewerUri = Uri.parse(item.content)
                            mediaViewerType = item.mediaKind ?: "image"
                        }
                        swipeDistance = 0f
                    }
                )
            }, contentAlignment = Alignment.Center) {
                if (mediaViewerType == "video") NexuraVideoPlayer(uri = mediaViewerUri!!, initialMuted = mediaViewerMuted, onClose = { mediaViewerUri = null; mediaViewerItems = emptyList(); mediaViewerStoryNext = null }, onEnded = { val next = mediaViewerStoryNext; mediaViewerStoryNext = null; mediaViewerUri = null; if (next != null) { selectedSocialStory = next; scope.launch { runCatching { socialStoryLikes = api.storyReaction(next.id) } } } else { mediaViewerItems = emptyList() } })
                else AsyncImage(model = mediaViewerUri, contentDescription = "Фото на весь экран", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                if (mediaViewerType != "video") {
                    Row(Modifier.align(Alignment.TopStart).fillMaxWidth().padding(start = 16.dp, top = 30.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Фото", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        if (mediaViewerItems.isNotEmpty()) Text("${mediaViewerIndex + 1} / ${mediaViewerItems.size}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        IconButton(onClick = { mediaViewerUri = null; mediaViewerItems = emptyList() }, modifier = Modifier.padding(start = 8.dp).background(Color(0x77000000), CircleShape)) {
                            Icon(Icons.Default.Close, "Закрыть", tint = Color.White)
                        }
                    }
                }
                if (mediaViewerItems.size > 1 && mediaViewerType != "video") Text("Свайпните влево или вправо", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp).background(Color(0x66000000), RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 7.dp))
            }
        }
    }

}
}
}

@Composable
private fun PeerProfileDialog(
    profile: UserProfile,
    presence: UserPresence?,
    stories: List<SocialMediaItem>,
    photos: List<SocialMediaItem>,
    chatMedia: List<MessageItem>,
    loading: Boolean,
    onClose: () -> Unit,
    onBlock: () -> Unit,
    onOpenSocialMedia: (SocialMediaItem) -> Unit,
    onOpenChatMedia: (MessageItem) -> Unit
) {
    Dialog(onDismissRequest = onClose) {
        Card(
            modifier = Modifier.fillMaxWidth().heightIn(max = 650.dp),
            colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Text("Профиль", color = MainText, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterStart))
                    IconButton(onClick = onClose) { Text("×", color = SecondaryText, fontSize = 24.sp) }
                }
                Box(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Accent, Accent2, Surface2)))) {
                    if (isVideoCover(profile.bannerUrl)) MutedVideoBanner(profile.bannerUrl, Modifier.fillMaxSize())
                    else if (profile.bannerUrl.isNotBlank()) AsyncImage(model = profile.bannerUrl, contentDescription = "Обложка профиля", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
                Avatar(profile.displayName, profile.avatar)
                Text(profile.displayName, color = MainText, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                if (profile.username.isNotBlank()) Text("@${profile.username}", color = SecondaryText, fontSize = 13.sp)
                presence?.takeIf { it.isVisible }?.let { p ->
                    Text(if (p.isOnline) "● В сети" else if (p.lastSeenAt != null) "Был(а) в ${messageTimeLabel(p.lastSeenAt)}" else "Не в сети",
                        color = if (p.isOnline) Success else SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
                if (profile.age != null) Text("${profile.age} лет", color = SecondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
                Text(profile.bio.ifBlank { "Пользователь пока ничего не рассказал о себе" }, color = MainText, fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(top = 14.dp))
                if (stories.isNotEmpty()) {
                    HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Surface2)
                    Text("Истории", color = MainText, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(stories, key = { it.id }) { story ->
                            Box(Modifier.size(82.dp).clip(RoundedCornerShape(12.dp)).background(Surface2).clickable { onOpenSocialMedia(story) }) {
                                if (story.mediaType == "video") {
                                    VideoThumbnail(Uri.parse(story.mediaUrl), Modifier.fillMaxSize()) { onOpenSocialMedia(story) }
                                } else AsyncImage(model = story.mediaUrl, contentDescription = "История", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            }
                        }
                    }
                }
                if (photos.isNotEmpty()) {
                    HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Surface2)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Фотографии профиля", color = MainText, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(photos.size.toString(), color = SecondaryText, fontSize = 12.sp)
                    }
                    photos.chunked(3).forEach { group ->
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            group.forEach { photo ->
                                AsyncImage(model = photo.mediaUrl, contentDescription = "Открыть фотографию профиля", modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(10.dp)).clickable { onOpenSocialMedia(photo) }, contentScale = ContentScale.Crop)
                            }
                            repeat(3 - group.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                OutlinedButton(onClick = onBlock, modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)) {
                    Icon(Icons.Default.Block, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Заблокировать пользователя")
                }
                HorizontalDivider(Modifier.padding(vertical = 16.dp), color = Surface2)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Медиа из чата", color = MainText, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("${chatMedia.size}", color = SecondaryText, fontSize = 12.sp)
                }
                if (loading) CircularProgressIndicator(Modifier.padding(20.dp), color = Accent)
                else if (chatMedia.isEmpty()) Text("Фото и видео пока нет", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(vertical = 16.dp))
                else chatMedia.chunked(3).forEach { group ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        group.forEach { item ->
                            Box(Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(10.dp)).background(Surface2).clickable { onOpenChatMedia(item) }) {
                                AsyncImage(model = item.content, contentDescription = "Открыть медиа из переписки", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                if (item.mediaKind == "video") Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.align(Alignment.Center).size(30.dp))
                            }
                        }
                        repeat(3 - group.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

private fun isVideoCover(value: String): Boolean =
    value.substringBefore("?").lowercase().let { it.endsWith(".mp4") || it.endsWith(".webm") || it.endsWith(".mov") || it.endsWith(".m4v") }

@Composable
private fun NexuraVideoPlayer(
    uri: Uri,
    initialMuted: Boolean = false,
    externalMuted: Boolean? = null,
    storyMode: Boolean = false,
    onClose: () -> Unit,
    onEnded: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var playbackError by remember(uri) { mutableStateOf<String?>(null) }
    var isPlaying by remember(uri) { mutableStateOf(true) }
    var position by remember(uri) { mutableLongStateOf(0L) }
    var duration by remember(uri) { mutableLongStateOf(0L) }
    var showControls by remember(uri) { mutableStateOf(true) }
    var dragging by remember(uri) { mutableStateOf(false) }
    var muted by remember(uri) { mutableStateOf(initialMuted) }
    val latestOnEnded = rememberUpdatedState(onEnded)

    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            volume = if (initialMuted) 0f else 1f
            repeatMode = Player.REPEAT_MODE_OFF
            prepare()
            playWhenReady = true
        }
    }
    BackHandler(enabled = true, onBack = onClose)
    DisposableEffect(player, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                playbackError = error.localizedMessage?.takeIf { it.isNotBlank() } ?: "Не удалось воспроизвести видео"
            }
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onPlaybackStateChanged(state: Int) {
                duration = player.duration.coerceAtLeast(0L)
                if (state == Player.STATE_READY) playbackError = null
                if (state == Player.STATE_ENDED) latestOnEnded.value?.invoke()
            }
        }
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> if (player.playWhenReady) player.play()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE,
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> player.pause()
                else -> Unit
            }
        }
        player.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
            player.release()
        }
    }
    LaunchedEffect(externalMuted, player) {
        if (externalMuted != null) player.volume = if (externalMuted) 0f else 1f
    }
    LaunchedEffect(player) {
        while (true) {
            if (!dragging) position = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.coerceAtLeast(0L)
            delay(200)
        }
    }
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(2800L)
            showControls = false
        }
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(factory = { ctx ->
            (LayoutInflater.from(ctx).inflate(R.layout.nexura_video_player, null, false) as PlayerView).apply {
                this.player = player
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                setKeepContentOnPlayerReset(true)
            }
        }, update = { view -> if (view.player !== player) view.player = player }, modifier = Modifier.fillMaxSize())
        if (!storyMode) {
            Box(Modifier.fillMaxSize().clickable { showControls = !showControls })
        }
        if (!storyMode) AnimatedVisibility(visible = showControls, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().height(100.dp).align(Alignment.TopCenter).statusBarsPadding().background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent))))
                Row(Modifier.align(Alignment.TopStart).fillMaxWidth().statusBarsPadding().padding(start = 12.dp, top = 8.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("NEXURA", color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                        Text("Видеоплеер", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = { muted = !muted; player.volume = if (muted) 0f else 1f; showControls = true }) {
                        Text(if (muted) "Включить звук" else "Выключить звук", color = Color.White, fontSize = 12.sp, maxLines = 1)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.background(Color(0x66000000), CircleShape)) { Icon(Icons.Default.Close, "Закрыть видео", tint = Color.White) }
                }
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000)))).padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 60.dp)) {
                    playbackError?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp)) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(formatNexuraTime(position), color = Color.White, fontSize = 11.sp)
                        Slider(
                            value = if (duration > 0L) position.coerceIn(0L, duration).toFloat() else 0f,
                            onValueChange = { value -> dragging = true; position = value.toLong() },
                            onValueChangeFinished = { if (duration > 0L) player.seekTo(position.coerceIn(0L, duration)); dragging = false },
                            valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                            enabled = duration > 0L,
                            modifier = Modifier.weight(1f).padding(horizontal = 9.dp),
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Accent, inactiveTrackColor = Color.White.copy(alpha = 0.3f))
                        )
                        Text(formatNexuraTime(duration), color = Color.White, fontSize = 11.sp)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                        IconButton(onClick = { player.seekTo((player.currentPosition - 10_000L).coerceAtLeast(0L)); showControls = true }, modifier = Modifier.size(48.dp)) { Text("−10", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                        IconButton(onClick = { if (player.isPlaying) player.pause() else player.play(); showControls = true }, modifier = Modifier.size(52.dp).background(Accent, CircleShape)) {
                            Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlaying) "Пауза" else "Воспроизвести", tint = Color.White, modifier = Modifier.size(27.dp))
                        }
                        IconButton(onClick = { player.seekTo((player.currentPosition + 10_000L).coerceAtMost(duration)); showControls = true }, modifier = Modifier.size(48.dp)) { Text("+10", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }
}
private fun formatNexuraTime(milliseconds: Long): String {
    val seconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    return "%d:%02d".format(seconds / 60, seconds % 60)
}

@Composable
private fun MutedVideoBanner(source: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var bannerPlaybackError by remember(source) { mutableStateOf(false) }
    val player = remember(source) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ONE
            setMediaItem(MediaItem.fromUri(source))
        }
    }
    DisposableEffect(player, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) { bannerPlaybackError = true }
            override fun onRenderedFirstFrame() { bannerPlaybackError = false }
        }
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> player.play()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE,
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> player.pause()
                else -> Unit
            }
        }
        player.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
            player.release()
        }
    }
    Box(modifier.clip(RoundedCornerShape(0.dp)).background(Brush.linearGradient(listOf(Accent, Accent2, Surface2)))) {
        AndroidView(modifier = Modifier.fillMaxSize(), factory = { ctx ->
            (LayoutInflater.from(ctx).inflate(R.layout.nexura_video_player, null, false) as PlayerView).apply {
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                setKeepContentOnPlayerReset(true)
                setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                this.player = player
                player.prepare()
                player.playWhenReady = true
            }
        }, update = { view ->
            if (view.player !== player) view.player = player
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED) && player.playWhenReady && !player.isPlaying) player.play()
        })
        if (bannerPlaybackError) {
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Accent, Accent2, Surface2))))
        }
    }
}

@Composable
private fun VideoThumbnail(uri: Uri, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var frame by remember(uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(uri) {
        frame = withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                if (uri.scheme == "file") {
                    retriever.setDataSource(uri.path ?: throw IOException("Видео недоступно"))
                } else {
                    retriever.setDataSource(uri.toString(), emptyMap())
                }
                retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            } catch (_: Exception) {
                null
            } finally {
                runCatching { retriever.release() }
            }
        }
    }
    Box(
        modifier.clip(RoundedCornerShape(12.dp)).background(Color.Black).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = frame
        if (bitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Кадр видео",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(Modifier.fillMaxSize().background(Surface2))
        }
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.62f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.PlayArrow, "Воспроизвести видео", tint = Color.White, modifier = Modifier.size(30.dp))
        }
    }
}

@Composable
private fun AudioMessagePlayer(
    uri: Uri,
    caption: String?,
    fileName: String?,
    mimeType: String?,
    messageId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val transcriptPrefs = remember(context) {
        runCatching {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "nexura_voice_transcripts",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrNull()
    }
    var transcript by remember(messageId) { mutableStateOf(runCatching { transcriptPrefs?.getString(messageId, null) }.getOrNull()) }
    var transcriptExpanded by remember(messageId) { mutableStateOf(false) }
    var transcribing by remember(messageId) { mutableStateOf(false) }
    var transcriptionError by remember(messageId) { mutableStateOf<String?>(null) }
    var playing by remember(uri) { mutableStateOf(false) }
    var loading by remember(uri) { mutableStateOf(false) }
    var durationMs by remember(uri) { mutableLongStateOf(0L) }
    var positionMs by remember(uri) { mutableLongStateOf(0L) }
    var dragging by remember(uri) { mutableStateOf(false) }

    LaunchedEffect(uri) {
        while (true) {
            val active = AudioPlaybackService.activeUri == uri.toString()
            loading = active && AudioPlaybackService.loading
            playing = active && AudioPlaybackService.playing
            if (active) {
                durationMs = AudioPlaybackService.durationMs
                if (!dragging) positionMs = AudioPlaybackService.positionMs
            } else {
                durationMs = 0L
                positionMs = 0L
            }
            delay(250)
        }
    }

    fun sendAudioAction(action: String, position: Long? = null) {
        val intent = Intent(context, AudioPlaybackService::class.java).setAction(action)
        if (position != null) intent.putExtra(AudioPlaybackService.EXTRA_POSITION, position)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Не удалось управлять аудио", Toast.LENGTH_SHORT).show()
        }
    }

    fun formatTime(value: Long): String {
        val seconds = value.coerceAtLeast(0L) / 1000L
        return String.format(Locale.getDefault(), "%d:%02d", seconds / 60L, seconds % 60L)
    }

    val title = fileName?.takeIf { it.isNotBlank() && it != "voice.m4a" }
        ?: if (mimeType?.startsWith("audio/") == true) "Аудиофайл" else "Голосовое сообщение"
    val subtitle = caption?.takeIf { it.isNotBlank() } ?: mimeType?.uppercase(Locale.getDefault()) ?: "ЗАЩИЩЁННОЕ АУДИО"
    val active = AudioPlaybackService.activeUri == uri.toString()

    Column(
        Modifier.widthIn(min = 270.dp, max = 320.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF49336B), Color(0xFF302443))))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(19.dp))
            .padding(horizontal = 13.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = {
                    when {
                        active && playing -> sendAudioAction(AudioPlaybackService.ACTION_PAUSE)
                        active -> sendAudioAction(AudioPlaybackService.ACTION_RESUME)
                        else -> {
                            val intent = Intent(context, AudioPlaybackService::class.java)
                                .setAction(AudioPlaybackService.ACTION_PLAY)
                                .putExtra(AudioPlaybackService.EXTRA_URI, uri.toString())
                                .putExtra(AudioPlaybackService.EXTRA_TITLE, title)
                                .putExtra(AudioPlaybackService.EXTRA_SUBTITLE, subtitle)
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
                                else context.startService(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Не удалось открыть аудиофайл", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                modifier = Modifier.size(46.dp).clip(CircleShape).background(Color.White)
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color(0xFF49336B), strokeWidth = 2.dp)
                else Icon(
                    if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                    if (playing) "Пауза" else "Воспроизвести",
                    tint = Color(0xFF49336B),
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Row(
                    Modifier.fillMaxWidth().height(34.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val heights = listOf(10,18,13,25,16,29,20,12,24,32,17,26,13,21,30,16,24,11,28,19,32,14,23,17,29,12,21,27,15,24,18,31)
                    heights.forEachIndexed { index, height ->
                        Box(
                            Modifier.weight(1f).height(height.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (active && durationMs > 0L && index.toFloat() / heights.size <= positionMs.toFloat() / durationMs.toFloat())
                                        Color.White
                                    else Color.White.copy(alpha = 0.48f)
                                )
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (loading) "Загрузка…" else formatTime(positionMs), color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp)
                    Text(if (durationMs > 0L) formatTime(durationMs) else "--:--", color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp)
                }
            }
            IconButton(
                onClick = {
                    if (!transcript.isNullOrBlank()) transcriptExpanded = !transcriptExpanded
                    else scope.launch {
                        transcribing = true
                        transcriptionError = null
                        try {
                            val result = AudioTranscriber.transcribe(context, uri)
                            transcript = result
                            runCatching { transcriptPrefs?.edit()?.putString(messageId, result)?.apply() }
                            transcriptExpanded = true
                        } catch (e: Exception) {
                            transcriptionError = e.message ?: "Не удалось расшифровать голосовое сообщение"
                        } finally { transcribing = false }
                    }
                },
                enabled = !transcribing,
                modifier = Modifier.size(34.dp)
            ) {
                if (transcribing) CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                else Icon(Icons.Default.KeyboardArrowDown, if (transcriptExpanded) "Скрыть расшифровку" else "Расшифровать", tint = Color.White.copy(alpha = 0.9f))
            }
        }
        if (transcribing) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 5.dp)) {
                CircularProgressIndicator(Modifier.size(13.dp), color = Accent, strokeWidth = 2.dp)
                Text("  Подготовка модели и распознавание речи…", color = SecondaryText, fontSize = 10.sp)
            }
        }
        transcriptionError?.let {
            Text(it, color = Danger, fontSize = 10.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
        if (transcriptExpanded && !transcript.isNullOrBlank()) {
            Divider(color = Accent.copy(alpha = 0.25f), modifier = Modifier.padding(vertical = 7.dp))
            Text("Расшифровка", color = Accent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
            Text(transcript.orEmpty(), color = MainText, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun AudioMessagePlayer(
    uri: Uri,
    caption: String?,
    fileName: String?,
    mimeType: String?
) {
    val context = LocalContext.current
    var playing by remember(uri) { mutableStateOf(false) }
    var loading by remember(uri) { mutableStateOf(false) }
    var durationMs by remember(uri) { mutableLongStateOf(0L) }
    var positionMs by remember(uri) { mutableLongStateOf(0L) }
    var dragging by remember(uri) { mutableStateOf(false) }

    LaunchedEffect(uri) {
        while (true) {
            val active = AudioPlaybackService.activeUri == uri.toString()
            loading = active && AudioPlaybackService.loading
            playing = active && AudioPlaybackService.playing
            if (active) {
                durationMs = AudioPlaybackService.durationMs
                if (!dragging) positionMs = AudioPlaybackService.positionMs
            } else {
                durationMs = 0L
                positionMs = 0L
            }
            delay(250)
        }
    }

    fun sendAudioAction(action: String, position: Long? = null) {
        val intent = Intent(context, AudioPlaybackService::class.java).setAction(action)
        if (position != null) intent.putExtra(AudioPlaybackService.EXTRA_POSITION, position)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Не удалось управлять аудио", Toast.LENGTH_SHORT).show()
        }
    }

    fun formatTime(value: Long): String {
        val seconds = value.coerceAtLeast(0L) / 1000L
        return String.format(Locale.getDefault(), "%d:%02d", seconds / 60L, seconds % 60L)
    }

    val title = fileName?.takeIf { it.isNotBlank() && it != "voice.m4a" }
        ?: if (mimeType?.startsWith("audio/") == true) "Аудиофайл" else "Голосовое сообщение"
    val subtitle = caption?.takeIf { it.isNotBlank() } ?: mimeType?.uppercase(Locale.getDefault()) ?: "ЗАЩИЩЁННОЕ АУДИО"
    val active = AudioPlaybackService.activeUri == uri.toString()

    Column(
        Modifier.widthIn(min = 245.dp, max = 300.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF30234B), Surface2)))
            .border(1.dp, Accent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = {
                    when {
                        active && playing -> sendAudioAction(AudioPlaybackService.ACTION_PAUSE)
                        active -> sendAudioAction(AudioPlaybackService.ACTION_RESUME)
                        else -> {
                            val intent = Intent(context, AudioPlaybackService::class.java)
                                .setAction(AudioPlaybackService.ACTION_PLAY)
                                .putExtra(AudioPlaybackService.EXTRA_URI, uri.toString())
                                .putExtra(AudioPlaybackService.EXTRA_TITLE, title)
                                .putExtra(AudioPlaybackService.EXTRA_SUBTITLE, subtitle)
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
                                else context.startService(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Не удалось открыть аудиофайл", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                modifier = Modifier.size(48.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Accent, Accent2)))
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(21.dp), color = Bg, strokeWidth = 2.dp)
                else Icon(
                    if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                    if (playing) "Пауза" else "Воспроизвести",
                    tint = Bg,
                    modifier = Modifier.size(27.dp)
                )
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(title, color = MainText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(subtitle, color = SecondaryText, fontSize = 10.sp, maxLines = 1, modifier = Modifier.padding(top = 3.dp))
            }
            Icon(Icons.Default.GraphicEq, contentDescription = "Аудио", tint = Accent, modifier = Modifier.padding(start = 6.dp).size(22.dp))
        }
        Slider(
            value = if (active && durationMs > 0L) positionMs.coerceIn(0L, durationMs).toFloat() else 0f,
            onValueChange = { dragging = true; positionMs = it.toLong() },
            onValueChangeFinished = {
                if (active && durationMs > 0L) sendAudioAction(AudioPlaybackService.ACTION_SEEK, positionMs.coerceIn(0L, durationMs))
                dragging = false
            },
            valueRange = 0f..(durationMs.coerceAtLeast(1L).toFloat()),
            enabled = active && durationMs > 0L,
            modifier = Modifier.fillMaxWidth().height(25.dp),
            colors = SliderDefaults.colors(
                thumbColor = Accent,
                activeTrackColor = Accent,
                inactiveTrackColor = SecondaryText.copy(alpha = 0.28f)
            )
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (loading) "Загрузка…" else formatTime(positionMs), color = SecondaryText, fontSize = 10.sp)
            Text(if (durationMs > 0L) formatTime(durationMs) else "--:--", color = SecondaryText, fontSize = 10.sp)
        }
    }
}


@Composable
private fun AudioMiniPlayer() {
    val context = LocalContext.current
    var active by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var dragging by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            active = AudioPlaybackService.activeUri != null
            playing = AudioPlaybackService.playing
            duration = AudioPlaybackService.durationMs
            if (!dragging) position = AudioPlaybackService.positionMs
            delay(250)
        }
    }
    if (!active) return

    fun command(action: String, seek: Long? = null) {
        val intent = Intent(context, AudioPlaybackService::class.java).setAction(action)
        if (seek != null) intent.putExtra(AudioPlaybackService.EXTRA_POSITION, seek)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        color = Surface1,
        shape = RoundedCornerShape(17.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Accent.copy(alpha = 0.22f)),
        shadowElevation = 8.dp
    ) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.GraphicEq, contentDescription = "Сейчас играет", tint = Accent, modifier = Modifier.size(21.dp))
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(AudioPlaybackService.currentTitle, color = MainText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("Продолжает воспроизводиться", color = SecondaryText, fontSize = 10.sp)
                }
                IconButton(onClick = { command(if (playing) AudioPlaybackService.ACTION_PAUSE else AudioPlaybackService.ACTION_RESUME) }) {
                    Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = if (playing) "Пауза" else "Продолжить", tint = Accent)
                }
                IconButton(onClick = { command(AudioPlaybackService.ACTION_STOP) }) {
                    Icon(Icons.Default.Close, contentDescription = "Остановить", tint = SecondaryText)
                }
            }
            Slider(
                value = if (duration > 0L) position.coerceIn(0L, duration).toFloat() else 0f,
                onValueChange = { dragging = true; position = it.toLong() },
                onValueChangeFinished = { command(AudioPlaybackService.ACTION_SEEK, position); dragging = false },
                valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                enabled = duration > 0L,
                modifier = Modifier.fillMaxWidth().height(20.dp),
                colors = SliderDefaults.colors(thumbColor = Accent, activeTrackColor = Accent, inactiveTrackColor = SecondaryText.copy(alpha = 0.25f))
            )
        }
    }
}


@Composable
private fun OwnProfileScreen(
    modifier: Modifier = Modifier,
    name: String,
    username: String,
    email: String,
    age: String,
    bio: String,
    avatar: String,
    bannerUrl: String,
    stories: List<SocialMediaItem>,
    photos: List<SocialMediaItem>,
    archive: List<SocialMediaItem>,
    busy: Boolean,
    onEdit: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenArchive: () -> Unit,
    onAddStory: () -> Unit,
    onOpenStory: (SocialMediaItem) -> Unit,
    onAddPhoto: () -> Unit,
    onOpenPhoto: (SocialMediaItem) -> Unit
) {
    var selectedSection by remember { mutableStateOf("posts") }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(208.dp).clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)).background(Surface2)) {
            if (isVideoCover(bannerUrl)) MutedVideoBanner(bannerUrl, Modifier.fillMaxSize())
            else if (bannerUrl.isNotBlank()) AsyncImage(model = bannerUrl, contentDescription = "Обложка профиля", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Color(0x220B0914)))
            TextButton(onClick = onEdit, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)) { Text("Изменить профиль", color = Color.White, fontSize = 14.sp) }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = (-42).dp)) {
            Box(Modifier.size(96.dp).clip(CircleShape).border(4.dp, Surface1, CircleShape).background(Surface1), contentAlignment = Alignment.Center) {
                if (avatar.startsWith("http")) AsyncImage(model = avatar, contentDescription = "Аватар профиля", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Text(avatar.ifBlank { "🙂" }, fontSize = 38.sp)
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = (-30).dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name.ifBlank { "Ваш профиль" }, color = MainText, fontSize = 27.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.7).sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 5.dp)) {
                Icon(Icons.Default.Shield, contentDescription = "Статус аккаунта", tint = SecondaryText, modifier = Modifier.size(15.dp))
                Text("В сети", color = SecondaryText, fontSize = 13.sp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).offset(y = (-12).dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            ProfileActionButton(Modifier.weight(1f), "Выбрать фото", Icons.Default.AddAPhoto, !busy, onAddPhoto)
            ProfileActionButton(Modifier.weight(1f), "Изменить", Icons.Default.Edit, true, onEdit)
            ProfileActionButton(Modifier.weight(1f), "Настройки", Icons.Default.Settings, true, onOpenSettings)
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp).padding(top = 28.dp)) {
            ProfileDetailValue(email.ifBlank { "Почта не указана" }, "Почта")
            ProfileDetailValue(bio.ifBlank { "О себе не заполнено" }, "О себе")
            ProfileDetailValue(if (username.isBlank()) "Не указано" else "@$username", "Имя пользователя")
            ProfileDetailValue(age.takeIf { it.isNotBlank() }?.let { "$it лет" } ?: "Не указано", "Возраст")
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 22.dp, bottom = 12.dp).clip(RoundedCornerShape(28.dp)).background(Surface1).border(1.dp, Surface2, RoundedCornerShape(28.dp)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ProfileSectionTab(Modifier.weight(1f), "Публикации", selectedSection == "posts") { selectedSection = "posts" }
            ProfileSectionTab(Modifier.weight(1f), "Архив публикаций", selectedSection == "archive") { selectedSection = "archive"; onOpenArchive() }
        }
        if (selectedSection == "posts") {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Публикации", color = MainText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text("${photos.size}", color = SecondaryText, fontSize = 12.sp)
                IconButton(onClick = onAddPhoto, enabled = !busy) { Icon(Icons.Default.Add, "Добавить публикацию", tint = Accent) }
            }
            if (photos.isEmpty()) Text("Пока нет публикаций", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
            else photos.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    row.forEach { photo -> AsyncImage(model = photo.mediaUrl, contentDescription = "Публикация профиля", modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(12.dp)).clickable { onOpenPhoto(photo) }, contentScale = ContentScale.Crop) }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(7.dp))
            }
        } else {
            if (archive.isEmpty()) Text(if (busy) "Загружаем архив…" else "Архив публикаций пуст", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
            else archive.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    row.forEach { item ->
                        Box(Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(12.dp)).background(Surface2).clickable { onOpenStory(item) }) {
                            if (item.mediaType == "video") Icon(Icons.Default.PlayArrow, "Открыть видео из архива", tint = Color.White, modifier = Modifier.align(Alignment.Center).size(32.dp))
                            else AsyncImage(model = item.mediaUrl, contentDescription = "Публикация из архива", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(7.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ProfileActionButton(modifier: Modifier, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Column(modifier.height(76.dp).clip(RoundedCornerShape(18.dp)).background(Surface1).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 4.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, contentDescription = null, tint = MainText, modifier = Modifier.size(23.dp))
        Text(label, color = MainText, fontSize = 11.sp, maxLines = 1, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun ProfileDetailValue(value: String, label: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 11.dp)) {
        Text(value, color = MainText, fontSize = 16.sp, maxLines = 2)
        Text(label, color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun ProfileSectionTab(modifier: Modifier, label: String, selected: Boolean, onClick: () -> Unit) {
    Box(modifier.clip(RoundedCornerShape(24.dp)).background(if (selected) Accent else Color.Transparent).clickable(onClick = onClick).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(label, color = if (selected) Color.White else MainText, fontSize = 12.sp, maxLines = 1)
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PeopleDirectoryScreen(
    modifier: Modifier = Modifier,
    users: List<UserItem>,
    query: String,
    loading: Boolean,
    hasMore: Boolean,
    onQueryChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onOpenProfile: (UserItem) -> Unit,
    onMessage: (UserItem) -> Unit
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Пользователи", color = MainText, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
                Text("Все пользователи Nexura", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
            }
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Surface1).border(1.dp, Surface2, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.GroupAdd, null, tint = Accent, modifier = Modifier.size(21.dp))
            }
        }
        OutlinedTextField(
            value = query, onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 8.dp),
            placeholder = { Text("Поиск по имени или @username") }, singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Accent) },
            trailingIcon = { if (query.isNotBlank()) IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Default.Close, "Очистить", tint = SecondaryText) } },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MainText, unfocusedTextColor = MainText, focusedBorderColor = Accent, unfocusedBorderColor = Surface2)
        )
        if (loading && users.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Accent) }
        } else if (users.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (query.length < 2 && query.isNotBlank()) "Введите минимум 2 символа" else "Пользователи не найдены", color = MainText, fontWeight = FontWeight.SemiBold)
                    Text("Здесь появятся все аккаунты Nexura", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(users, key = { it.id }) { person ->
                    Row(
                        Modifier.fillMaxWidth().animateItemPlacement()
                            .clip(RoundedCornerShape(17.dp)).background(Surface1)
                            .animateContentSize(spring(dampingRatio = 0.82f, stiffness = 420f))
                            .clickable { onOpenProfile(person) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(person.displayName, person.avatar)
                        Column(Modifier.weight(1f).padding(start = 11.dp, end = 8.dp)) {
                            Text(person.displayName, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                            Text(if (person.username.isNotBlank()) "@${person.username}" else "Пользователь Nexura", color = Accent, fontSize = 11.sp, maxLines = 1)
                        }
                        TextButton(onClick = { onMessage(person) }) { Text("Написать", maxLines = 1) }
                    }
                }
                if (hasMore) item { OutlinedButton(onClick = onLoadMore, enabled = !loading, modifier = Modifier.fillMaxWidth().padding(top = 5.dp), shape = RoundedCornerShape(14.dp)) { Text(if (loading) "Загружаем…" else "Показать ещё") } }
            }
        }
    }
}

@Composable
private fun NexuraBottomBar(selected: String, profileSelected: Boolean, onSelect: (String) -> Unit, onProfile: () -> Unit) {
    // Edge-to-edge navigation dock: no floating outer margins or nested active tile.
    Surface(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        color = Surface1,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Surface2.copy(alpha = 0.72f))
    ) {
        Row(
            Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Triple("chats", "Чаты", Icons.Default.ChatBubbleOutline),
                Triple("contacts", "Пользователи", Icons.Default.GroupAdd),
                Triple("settings", "Настройки", Icons.Default.Settings)
            ).forEach { (key, label, icon) ->
                val active = selected == key && !profileSelected
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(key) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        Modifier.size(width = 52.dp, height = 34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) Accent.copy(alpha = 0.17f) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = label,
                            tint = if (active) Accent else SecondaryText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        label,
                        color = if (active) Accent else SecondaryText,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            Column(
                Modifier.weight(1f).fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onProfile() },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    Modifier.size(width = 52.dp, height = 34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (profileSelected) Accent.copy(alpha = 0.17f) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Профиль",
                        tint = if (profileSelected) Accent else SecondaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    "Профиль",
                    color = if (profileSelected) Accent else SecondaryText,
                    fontSize = 10.sp,
                    fontWeight = if (profileSelected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
private fun isRetryableOutboxFailure(error: Throwable): Boolean {
    var current: Throwable? = error
    val visited = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<Throwable, Boolean>())
    while (current != null && visited.add(current)) {
        if (current is NexuraHttpException) {
            return current.statusCode == 408 || current.statusCode == 425 ||
                current.statusCode == 429 || current.statusCode in 500..599
        }
        if (current is java.net.UnknownHostException ||
            current is java.net.ConnectException ||
            current is java.net.SocketTimeoutException ||
            current is java.net.SocketException ||
            current is java.net.NoRouteToHostException ||
            current is java.io.InterruptedIOException) return true
        current = current.cause
    }
    return false
}

private fun messageTimeLabel(value: String): String {
    // Presence timestamps are stored in UTC; render them in this device's
    // current timezone so travel and automatic timezone changes are respected.
    return runCatching {
        val instant = java.time.Instant.parse(value)
        java.time.format.DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
            .withZone(java.time.ZoneId.systemDefault())
            .format(instant)
    }.getOrElse {
        runCatching {
            val instant = java.time.OffsetDateTime.parse(value).toInstant()
            java.time.format.DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
                .withZone(java.time.ZoneId.systemDefault())
                .format(instant)
        }.getOrElse { value.take(16).replace("T", " ") }
    }
}

private fun messageDateKey(value: String): String {
    val zone = java.time.ZoneId.systemDefault()
    return runCatching { java.time.Instant.parse(value).atZone(zone).toLocalDate().toString() }
        .getOrElse {
            runCatching { java.time.OffsetDateTime.parse(value).atZoneSameInstant(zone).toLocalDate().toString() }
                .getOrElse { value.take(10) }
        }
}

private fun messageDateLabel(value: String): String {
    val date = runCatching { java.time.LocalDate.parse(messageDateKey(value)) }.getOrNull()
        ?: return messageDateKey(value)
    val today = java.time.LocalDate.now(java.time.ZoneId.systemDefault())
    return when (date) {
        today -> "Сегодня"
        today.minusDays(1) -> "Вчера"
        else -> date.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru")))
    }
}

private fun chatTimeLabel(value: String?): String {
    if (value.isNullOrBlank()) return ""
    val time = value.substringAfter("T", "").take(5)
    return if (time.length == 5) time else value.take(10)
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboard: ImeAction = ImeAction.Next
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        label = { Text(label) }, placeholder = { Text(placeholder) },
        singleLine = true, shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(imeAction = keyboard),
        colors = authFieldColors()
    )
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Accent.copy(alpha = 0.88f),
    unfocusedBorderColor = Surface2.copy(alpha = 0.9f),
    focusedContainerColor = Surface1,
    unfocusedContainerColor = Surface1,
    disabledContainerColor = Surface1,
    focusedLabelColor = Accent,
    unfocusedLabelColor = SecondaryText,
    cursorColor = Accent,
    focusedTextColor = MainText,
    unfocusedTextColor = MainText,
    focusedPlaceholderColor = SecondaryText,
    unfocusedPlaceholderColor = SecondaryText
)

private fun chatMessagePreview(message: MessageItem, ownUserId: String): String {
    val body = when (message.messageType.lowercase()) {
        "call" -> "Звонок"
        "image", "photo" -> message.mediaCaption?.takeIf { it.isNotBlank() } ?: "Фото"
        "video" -> message.mediaCaption?.takeIf { it.isNotBlank() } ?: "Видео"
        "voice", "audio" -> "Голосовое сообщение"
        "file" -> message.mediaFileName?.let { "Файл: $it" } ?: "Файл"
        else -> when (message.mediaKind?.lowercase()) {
            "image", "photo" -> message.mediaCaption?.takeIf { it.isNotBlank() } ?: "Фото"
            "video" -> message.mediaCaption?.takeIf { it.isNotBlank() } ?: "Видео"
            "voice", "audio" -> "Голосовое сообщение"
            "file" -> message.mediaFileName?.let { "Файл: $it" } ?: "Файл"
            else -> message.content.trim().ifBlank { "Сообщение" }
        }
    }
    val prefix = if (message.senderId == ownUserId) "Вы: " else ""
    return (prefix + body).replace(Regex("\\s+"), " ").take(100)
}

@Composable
private fun AnimatedReactionPickerItem(
    emoji: String,
    animationEnabled: Boolean,
    durationMs: Int,
    onClick: () -> Unit
) {
    var pressed by remember(emoji) { mutableStateOf(false) }
    val motionSpec = when {
        !animationEnabled -> snap()
        durationMs <= 120 -> tween<Float>(durationMillis = durationMs)
        else -> spring(dampingRatio = 0.48f, stiffness = 520f)
    }
    val scale by animateFloatAsState(
        targetValue = if (pressed && animationEnabled) 1.22f else 1f,
        animationSpec = motionSpec,
        label = "reaction-picker-scale"
    )
    val lift by animateFloatAsState(
        targetValue = if (pressed && animationEnabled && emoji == "👍") -9f else if (pressed && animationEnabled && emoji == "🔥") -4f else 0f,
        animationSpec = motionSpec,
        label = "reaction-picker-lift"
    )
    LaunchedEffect(pressed, animationEnabled, durationMs) {
        if (pressed) {
            if (animationEnabled) delay(if (durationMs <= 120) 80 else 140)
            onClick()
            pressed = false
        }
    }
    Box(
        Modifier.size(38.dp).graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationY = lift * density
        }.clip(CircleShape).background(if (pressed && animationEnabled) Accent.copy(alpha = 0.24f) else Surface2)
            .clickable {
                if (!pressed) {
                    if (animationEnabled) pressed = true else onClick()
                }
            },
        contentAlignment = Alignment.Center
    ) { Text(emoji, fontSize = 21.sp) }
}

@Composable
private fun AnimatedReactionChip(
    emoji: String,
    count: Int,
    selected: Boolean,
    animationEnabled: Boolean,
    durationMs: Int,
    onClick: () -> Unit
) {
    var pulse by remember(emoji) { mutableStateOf(false) }
    val floatSpec = when {
        !animationEnabled -> snap()
        durationMs <= 120 -> tween<Float>(durationMillis = durationMs)
        else -> spring(dampingRatio = 0.46f, stiffness = 520f)
    }
    val colorSpec = when {
        !animationEnabled -> snap()
        durationMs <= 120 -> tween<Color>(durationMillis = durationMs)
        else -> spring(stiffness = 420f)
    }
    val scale by animateFloatAsState(
        targetValue = if (pulse && animationEnabled) 1.04f else 1f,
        animationSpec = floatSpec,
        label = "reaction-chip-scale"
    )
    val emojiScale by animateFloatAsState(
        targetValue = if (pulse && animationEnabled) 1.18f else 1f,
        animationSpec = floatSpec,
        label = "reaction-chip-emoji-scale"
    )
    val chipColor by animateColorAsState(
        targetValue = if (selected) Accent.copy(alpha = 0.92f) else Surface2.copy(alpha = 0.96f),
        animationSpec = colorSpec,
        label = "reaction-chip-color"
    )
    LaunchedEffect(pulse, animationEnabled, durationMs) {
        if (pulse) {
            if (animationEnabled) delay(if (durationMs <= 120) 160 else 260)
            pulse = false
        }
    }
    Row(
        Modifier.padding(end = 5.dp)
            .height(30.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(chipColor)
            .border(1.dp, if (selected) Accent else SecondaryText.copy(alpha = 0.22f), CircleShape)
            .clickable {
                if (!pulse) {
                    if (animationEnabled) pulse = true
                    onClick()
                }
            }
            .then(if (animationEnabled) Modifier.animateContentSize(if (durationMs <= 120) tween(durationMillis = durationMs) else spring(dampingRatio = 0.82f, stiffness = 480f)) else Modifier)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            emoji,
            fontSize = 14.sp,
            modifier = Modifier.graphicsLayer { scaleX = emojiScale; scaleY = emojiScale }
        )
        Text(count.toString(), color = MainText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp))
    }
}

@Composable
private fun ChatListAvatar(name: String, avatar: String?, isGroup: Boolean, hasUnread: Boolean, isOnline: Boolean = false) {
    val imageUrl = avatar?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
    val emoji = avatar?.takeIf { it.isNotBlank() && imageUrl == null && it != "null" }
        ?: name.takeIf { it in listOf("🙂", "😎", "🦊", "🐼", "🐸", "🐱", "🚀", "🌙") }
    Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(52.dp)
                .clip(CircleShape)
                .background(Surface2)
                .padding(2.dp)
                .clip(CircleShape)
                .background(Surface1)
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isGroup -> Box(
                    Modifier.fillMaxSize().clip(CircleShape)
                        .background(Surface2),
                    contentAlignment = Alignment.Center
                ) { Text("👥", fontSize = 23.sp) }
                imageUrl != null -> AsyncImage(
                    model = imageUrl,
                    contentDescription = "Аватар $name",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                !emoji.isNullOrBlank() -> Box(
                    Modifier.fillMaxSize().clip(CircleShape).background(Surface2),
                    contentAlignment = Alignment.Center
                ) { Text(emoji, fontSize = 23.sp) }
                else -> Box(
                    Modifier.fillMaxSize().clip(CircleShape).background(Surface2),
                    contentAlignment = Alignment.Center
                ) {
                    Text(name.trim().firstOrNull()?.uppercase() ?: "N", color = MainText, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                }
            }
        }
        if (isOnline && !isGroup) {
            Box(
                Modifier.align(Alignment.TopEnd).size(13.dp).clip(CircleShape)
                    .background(Success).border(2.dp, Bg, CircleShape)
            )
        }
        AnimatedVisibility(
            visible = hasUnread,
            enter = fadeIn() + scaleIn(initialScale = 0.45f),
            exit = fadeOut() + shrinkVertically(),
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Box(
                Modifier.size(12.dp).clip(CircleShape)
                    .background(Accent)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(Bg)
            )
        }
    }
}

@Composable
private fun Avatar(name: String, avatar: String? = null) {
    val imageUrl = avatar?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
    val emoji = avatar?.takeIf { it.isNotBlank() && imageUrl == null && it != "null" }
        ?: name.takeIf { it in listOf("🙂", "😎", "🦊", "🐼", "🐸", "🐱", "🚀", "🌙") }
    Box(Modifier.size(50.dp).clip(CircleShape).background(Surface2).border(1.dp, Accent.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
        when {
            imageUrl != null -> AsyncImage(model = imageUrl, contentDescription = "Аватар $name", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            !emoji.isNullOrBlank() -> Text(emoji, fontSize = 23.sp)
            else -> Text(name.trim().firstOrNull()?.uppercase() ?: "N", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
private fun GroupAvatar() {
    Box(Modifier.size(50.dp).clip(CircleShape).background(Surface2), contentAlignment = Alignment.Center) {
        Text("👥", fontSize = 22.sp)
    }
}
