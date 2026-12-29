package android.app;

import android.media.AudioAttributes;
import android.net.Uri;
import android.provider.Settings;

public class NotificationChannel {
	private final String id;
	private CharSequence name;
	private int importance;
	private String description;
	private String group;
	private String parentChannelId;
	private String conversationId;
	private int lockscreenVisibility = -1000; // VISIBILITY_NO_OVERRIDE
	private boolean showBadge = true;
	private boolean bypassDnd;
	private boolean lights;
	private int lightColor;
	private boolean vibrate;
	private long[] vibrationPattern;
	private Uri sound = Settings.System.DEFAULT_NOTIFICATION_URI;
	private AudioAttributes audioAttributes = Notification.AUDIO_ATTRIBUTES_DEFAULT;

	public NotificationChannel(String id, CharSequence name, int importance) {
		this.id = id;
		this.name = name;
		this.importance = importance;
	}

	public String getId() { return id; }
	public CharSequence getName() { return name; }
	public void setName(CharSequence name) { this.name = name; }
	public int getImportance() { return importance; }
	public void setImportance(int importance) { this.importance = importance; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getGroup() { return group; }
	public void setGroup(String group) { this.group = group; }

	public void setConversationId(String parentChannelId, String conversationId) {
		this.parentChannelId = parentChannelId;
		this.conversationId = conversationId;
	}

	public String getParentChannelId() { return parentChannelId; }
	public String getConversationId() { return conversationId; }
	public boolean isImportantConversation() { return false; }
	public boolean isDemoted() { return false; }
	public boolean canBubble() { return false; }

	public int getLockscreenVisibility() { return lockscreenVisibility; }
	public void setLockscreenVisibility(int visibility) { lockscreenVisibility = visibility; }
	public boolean canShowBadge() { return showBadge; }
	public void setShowBadge(boolean show) { showBadge = show; }
	public boolean canBypassDnd() { return bypassDnd; }
	public void setBypassDnd(boolean bypassDnd) { this.bypassDnd = bypassDnd; }

	public void enableLights(boolean enabled) { lights = enabled; }
	public boolean shouldShowLights() { return lights; }
	public void setLightColor(int color) { lightColor = color; }
	public int getLightColor() { return lightColor; }

	public void setVibrationPattern(long[] pattern) {
		vibrationPattern = pattern == null ? null : pattern.clone();
		vibrate = pattern != null && pattern.length > 0;
	}

	public long[] getVibrationPattern() {
		return vibrationPattern == null ? null : vibrationPattern.clone();
	}

	public void enableVibration(boolean enabled) { vibrate = enabled; }
	public boolean shouldVibrate() { return vibrate; }

	public void setSound(Uri uri, AudioAttributes attrs) {
		sound = uri;
		audioAttributes = attrs;
	}

	public Uri getSound() { return sound; }
	public AudioAttributes getAudioAttributes() { return audioAttributes; }
}
