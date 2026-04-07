package remotedvr.swiftconnection;

public class Meta {
    public static int MAX_DIVIDE_AMOUNT = 4;
    public static void setMaxDivideAmount(int maxDivideAmount) {
        Meta.MAX_DIVIDE_AMOUNT = maxDivideAmount;
    }

    public static final String HANDLE_APP_ON_BACKGROUND = "HANDLE_APP_ON_BACKGROUND";
    public static final String HANDLE_APP_ON_FOREGROUND = "HANDLE_APP_ON_FOREGROUND";
    public static final int PTZ_OF_UTC_ENTER = 127;

    public static final int GO_TO_ADD_DVR_ACTIVITY_REQUEST = 1;
    public static final int GO_TO_CALENDAR_ACTIVITY_REQUEST = 2;
    public static final int GO_TO_MANAGE_DVR_ACTIVITY_REQUEST = 3;

    public static final int HANDLE_EVENT_VLOSS = 0x00c0;
    public static final int HANDLE_EVENT_MOTION = 0x00c1;
    public static final int HANDLE_STREAM_SETACTIVE = 0x00c2;
    public static final int NOTIFICATION_PLAY = 0x00c3;
    public static final int NOTIFICATION_LIVE = 0x00c4;
    public static final int NOTIFICATION_VIEW_UPDATE = 0x00c5;
    public static final int GOTO_LOGINPAGE = 0x00d0;
    public static final int REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_ON = 0xaa;
    public static final int REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_OFF = 0xab;
    public static final int REQUEST_PERMISSION_WRITE_FILE_TO_STORAGE = 0xac;
    public static final int REQUEST_PERMISSION_WRITE_FILE_FOR_BACKUP = 0xad;

    public static final String PLAY_DATETIME_YEAR    = "Y";
    public static final String PLAY_DATETIME_MONTH   = "M";
    public static final String PLAY_DATETIME_DAY     = "D";
    public static final String PLAY_DATETIME_HOUR    = "H";
    public static final String PLAY_DATETIME_MINUTE  = "m";
    public static final String PLAY_DATETIME_SENCOND = "S";
    public static final String PLAY_TYPE             = "type";
    public static final String PLAY_CHANNEL          = "channel";
    public static final String PLAY_DIVIDE			 = "divide";
    public static final String PLAY_VISUALID         = "visualID";

    public static final int ADD_ITEM_MESSAGE = 1;

    public static final String CONNECTED_DVR_ACTION = "CONNECTED_DVR_ACTION";
    public static final String DISCONNECTED_DVR_ACTION = "DISCONNECTED_DVR_ACTION";
    public static final String SHOW_MAIN_PROGRESS_BAR_ACTION = "SHOW_MAIN_PROGRESS_BAR_ACTION";
    public static final String HIDE_MAIN_PROGRESS_BAR_ACTION = "HIDE_MAIN_PROGRESS_BAR_ACTION";
    public static final String HANDLE_STREAM_QUALITY_CHANGED = "HANDLE_STREAM_QUALITY_CHANGED";
    public static final String HANDLE_NOTIFICATION_VIEW_UPDATED = "HANDLE_NOTIFICATION_VIEW_UPDATED";
    public static final String HANDLE_CONNECTION_FAILED = "HANDLE_CONNECTION_FAILED";
    public static final String HANDLE_NOTIFICATION_PLAY = "HANDLE_NOTIFICATION_PLAY";
    public static final String HANDLE_VIDEO_LOSS_CHANGED = "HANDLE_VIDEO_LOSS_CHANGED";
    public static final String HANDLE_VIDEO_MOTION_CHANGED = "HANDLE_VIDEO_MOTION_CHANGED";
    public static final String HANDLE_MICROPHONE_ENABLED = "HANDLE_MICROPHONE_ENABLED";
    public static final String HANDLE_MICROPHONE_DISABLED = "HANDLE_MICROPHONE_DISABLED";
    public static final String HANDLE_SOUND_OFF = "HANDLE_SOUND_OFF";
    public static final String HANDLE_SOUND_ON = "HANDLE_SOUND_ON";
    public static final String HANDLE_PTZ_ENABLED = "HANDLE_PTZ_ENABLED";
    public static final String HANDLE_PTZ_DISABLED = "HANDLE_PTZ_DISABLED";
    public static final String HANDLE_CHANNEL_CHANGED = "HANDLE_CHANNEL_CHANGED";
    public static final String HANDLE_STREAM_SETACTIVE_ACTION = "HANDLE_STREAM_SETACTIVE_ACTION";
    public static final String UPDATE_SEEKBAR = "UPDATE_SEEKBAR";
    public static final String HANDLE_NO_RECORDED_DATA = "HANDLE_NO_RECORDED_DATA";
    public static final String START_DECODE_STREAM_VIEW = "START_DECODE_STREAM_VIEW";
    public static final String FINISH_DECODE_STREAM_VIEW = "FINISH_DECODE_STREAM_VIEW";
    public static final String HANDLE_STREAM_FORWARD = "HANDLE_STREAM_FORWARD";
    public static final String HANDLE_STREAM_REWIND = "HANDLE_STREAM_REWIND";
    public static final String HANDLE_STREAM_FORWARD_RESTORE = "HANDLE_STREAM_FORWARD_RESTORE";
    public static final String HANDLE_STREAM_REWIND_RESTORE = "HANDLE_STREAM_REWIND_RESTORE";
    public static final String HANDLE_STREAM_SET_SPEED = "HANDLE_STREAM_SET_SPEED";
    public static final String HANDLE_STREAM_PAUSE = "HANDLE_STREAM_PAUSE";
    public static final String HANDLE_STREAM_PLAY = "HANDLE_STREAM_PLAY";
    public static final String START_PLAYBACK_STREAM = "START_PLAYBACK_STREAM";
    public static final String ENABLE_CHANNEL_SOUND = "ENABLE_CHANNEL_SOUND";
    public static final String ENABLE_AUTO_CHANNEL_SOUND = "ENABLE_AUTO_CHANNEL_SOUND";
    public static final String MUTE_CHANNEL_SOUND = "MUTE_CHANNEL_SOUND";
    public static final String CLICK_SINGLE_TAP_ON_GLPANEL = "CLICK_SINGLE_TAP_ON_GLPANEL";
    public static final String GET_PTZ_COUNT = "GET_PTZ_COUNT";
    public static final String HANDLE_ON_TOUCH_FOR_PTZ = "HANDLE_ON_TOUCH_FOR_PTZ";
    public static final String HANDLE_NOTIFICATION_PLAY_EVENT = "HANDLE_NOTIFICATION_PLAY_EVENT";
    public static final String HANDLE_STREAM_DOWNLOAD_RATE_ACTION = "HANDLE_PEERSTREAM_DOWNLOAD_RATE_ACTION";
    public static final String HANDLE_STREAM_DATETIME_ACTION = "HANDLE_PEERSTREAM_DATETIME_ACTION";
    public static final String HANDLE_STREAM_FIRSTFRAMEGOT = "HANDLE_PEERSTREAM_FIRSTFRAMEGOT";
    public static final String HANDLE_STREAM_SET_CHANNELS_MASK = "HANDLE_STREAM_SET_CHANNELS_MASK";
    public static final String HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED = "HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED";
    public static final String HANDLE_DOWNLOAD_PROGRESS = "HANDLE_DOWNLOAD_PROGRESS";
    public static final String HANDLE_DOWNLOAD_COMPLETED = "HANDLE_DOWNLOAD_COMPLETED";
    public static final String HANDLE_DOWNLOAD_ERROR = "HANDLE_DOWNLOAD_ERROR";
    public static final String DOWNLOAD_PROGRESS_KEY = "DOWNLOAD_PROGRESS_KEY";
    public static final String DOWNLOAD_BACKUP_ID_KEY = "DOWNLOAD_BACKUP_ID_KEY";
    public static final String HANDLE_LOCAL_FILE_CHANGED = "HANDLE_LOCAL_FILE_CHANGED";
    public static final String HANDLE_DO_BACKUP = "HANDLE_DO_BACKUP";
    public static final String HANDLE_SAVING_BACKUP_INFO = "HANDLE_SAVING_BACKUP_INFO";
    public static final String HANDLE_FINISH_DOING_BACKUP = "HANDLE_FINISH_DOING_BACKUP";
    public static final String HANDLE_UPDATE_LOG_LIST = "HANDLE_UPDATE_LOG_LIST";

    public static final String DVRHOSTS_MODE_KEY = "DVRHOSTS_MODE_KEY";
    public static final String VIDEO_LOSS_CHANGED_EVENT_ARGS_KEY = "VIDEO_LOSS_CHANGED_EVENT_ARGS_KEY";
    public static final String VIDEO_MOTION_CHANGED_EVENT_ARGS_KEY = "VIDEO_MOTION_CHANGED_EVENT_ARGS_KEY";
    public static final String CHANNEL_NAME_KEY = "CHANNEL_NAME_KEY";
    public static final String CHANNEL_DIVIDE_KEY = "CHANNEL_DIVIDE_KEY";
    public static final String CHANNEL_VISUAL_ID_KEY = "CHANNEL_VISUAL_ID_KEY";
    public static final String UPDATE_SEEKBAR_KEY = "UPDATE_SEEKBAR_KEY";
    public static final String AVAILABLE_PRESET_LENGTH_KEY = "AVAILABLE_PRESET_LENGTH_KEY";
    public static final String MOTION_EVENT_FIRST_KEY = "MOTION_EVENT_FIRST_KEY";
    public static final String MOTION_EVENT_SECOND_KEY = "MOTION_EVENT_SECOND_KEY";
    public static final String X_FOR_PTZ_MOVE_KEY = "X_FOR_PTZ_MOVE_KEY";
    public static final String Y_FOR_PTZ_MOVE_KEY = "Y_FOR_PTZ_MOVE_KEY";
    public static final String DOWNLOAD_RATE_KEY = "DOWNLOAD_RATE_KEY";
    public static final String DATETIME_KEY = "DATETIME_KEY";
    public static final String IS_NEEDED_TO_SHOW_SETTING_PROMPT = "IS_NEEDED_TO_SHOW_SETTING_PROMPT";
    public static final String IS_NEEDED_TO_SHOW_SYSTEM_INFO = "IS_NEEDED_TO_SHOW_SYSTEM_INFO";
    public static final String DOWNLOADING_BACKUPS_KEY = "DOWNLOADING_BACKUPS_KEY";
    public static final String SELECTED_CHANNELS_KEY = "SELECTED_CHANNELS_KEY";
    public static final String RECORD_DATE_KEY = "RECORD_DATE_KEY";
    public static final String FILE_NAME_KEY = "FILE_NAME_KEY";
    public static final String FILE_SIZE_KEY = "FILE_SIZE_KEY";
    public static final String CHANNEL_KEY = "CHANNEL_KEY";
    public static final String UPLOAD_DATE_KEY = "UPLOAD_DATE_KEY";
    public static final String IS_FROM_START_BTN_KEY = "IS_FROM_START_BTN_KEY";
    public static final String IS_STREAM_PAUSE_KEY = "IS_STREAM_PAUSE_KEY";
    public static final String IS_SUCCESSFUL_DOING_BACKUP_KEY = "IS_SUCCESSFUL_DOING_BACKUP_KEY";
    public static final String IS_FOR_EVENT_PLAYBACK = "IS_FOR_EVENT_PLAYBACK";
    public static final String SELECTED_YEAR_FOR_LOG_KEY = "SELECTED_YEAR_FOR_LOG_KEY";
    public static final String SELECTED_MONTH_FOR_LOG_KEY = "SELECTED_MONTH_FOR_LOG_KEY";
    public static final String SELECTED_DAY_FOR_LOG_KEY = "SELECTED_DAY_FOR_LOG_KEY";
    public static final String UPDATED_LOG_MAP_KEY = "UPDATED_LOG_MAP_KEY";
}
