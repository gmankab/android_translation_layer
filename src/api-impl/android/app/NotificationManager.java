package android.app;

import android.app.Notification.MediaStyle;
import android.atl.ATLLoadedApp;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.StatusBarNotification;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NotificationManager {

	public static final int IMPORTANCE_NONE = 0;
	private static int mpris_notification_id = -1;
	private final Map<String, NotificationChannel> channels = new LinkedHashMap<>();
	private final Map<String, NotificationChannelGroup> groups = new LinkedHashMap<>();

	public void cancelAll() {}

	public void notify(String tag, int id, Notification notification) {
		if (notification.style instanceof MediaStyle) { // MPRIS content is handled by MediaSession implementation
			if (mpris_notification_id == -1) {
				Application application = ATLLoadedApp.getPrimaryApplication().getApplication();
				nativeShowMPRIS(application.getPackageName(), application.get_app_label());
				mpris_notification_id = id;
			}
			return;
		}

		NotificationChannel channel = getNotificationChannel(notification.getChannelId(), notification.getShortcutId());
		if (channel != null && channel.getImportance() == IMPORTANCE_NONE)
			return;

		long builder = nativeInitBuilder();
		for (Notification.Action action : notification.actions) {
			// A desktop button cannot collect a reply or authenticate the user.
			if (action.getRemoteInputs() != null || action.isAuthenticationRequired())
				continue;
			int intentType = -1;
			Intent intent = null;
			if (action.intent != null) {
				intentType = action.intent.type;
				intent = action.intent.intent;
			}
			nativeAddAction(builder, action.title, intentType, intent);
		}
		int intentType = -1;
		Intent intent = null;
		if (notification.intent != null) {
			intentType = notification.intent.type;
			intent = notification.intent.intent;
		}
		String iconPath = notification.iconPath == null || notification.iconPath.endsWith(".xml") ? null : notification.iconPath;
		nativeShowNotification(builder, id, notification.title, notification.text, iconPath, notification.ongoing, intentType, intent);
	}

	public void notify(int id, Notification notification) {
		notify(null, id, notification);
	}

	public void cancel(String tag, final int id) {
		// remove_notification doesn't work reliably when sent directly after add_notification in GNOME session.
		// So we give some extra delay here.
		new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
			@Override
			public void run() {
				if (mpris_notification_id == id) {
					mpris_notification_id = -1;
					nativeCancelMPRIS();
				} else {
					nativeCancel(id);
				}
			}
		}, 100);
	}

	public void cancel(int id) {
		cancel(null, id);
	}

	public synchronized void createNotificationChannel(NotificationChannel channel) {
		channels.put(channel.getId(), channel);
	}

	protected native long nativeInitBuilder();
	protected native void nativeAddAction(long builder, String title, int intentType, Intent intent);
	protected native void nativeShowNotification(long builder, int id, String title, String text, String iconPath, boolean ongoing, int intentType, Intent intent);
	protected native void nativeShowMPRIS(String packageName, String identiy);
	protected native void nativeCancel(int id);
	protected native void nativeCancelMPRIS();

	public synchronized void createNotificationChannelGroup(NotificationChannelGroup group) {
		groups.put(group.getId(), group);
	}

	public synchronized List<NotificationChannel> getNotificationChannels() {
		return new ArrayList<>(channels.values());
	}

	public synchronized NotificationChannelGroup getNotificationChannelGroup(String groupId) {
		NotificationChannelGroup group = groups.get(groupId);
		if (group == null)
			return null;
		NotificationChannelGroup result = new NotificationChannelGroup(groupId, group.getName());
		result.setDescription(group.getDescription());
		for (NotificationChannel channel : channels.values()) {
			if (groupId.equals(channel.getGroup()))
				result.getChannels().add(channel);
		}
		return result;
	}

	public synchronized List<NotificationChannelGroup> getNotificationChannelGroups() {
		List<NotificationChannelGroup> result = new ArrayList<>();
		for (String id : groups.keySet())
			result.add(getNotificationChannelGroup(id));
		return result;
	}

	public boolean areNotificationsEnabled() {
		return true;
	}

	public boolean canUseFullScreenIntent() {
		return false;
	}

	public synchronized void deleteNotificationChannel(String channelId) {
		channels.remove(channelId);
	}

	public synchronized void deleteNotificationChannelGroup(String groupId) {
		if (groups.remove(groupId) == null)
			return;
		Iterator<NotificationChannel> it = channels.values().iterator();
		while (it.hasNext()) {
			if (groupId.equals(it.next().getGroup()))
				it.remove();
		}
	}

	public void createNotificationChannelGroups(List<NotificationChannelGroup> groups) {
		for (NotificationChannelGroup group : groups)
			createNotificationChannelGroup(group);
	}

	public void createNotificationChannels(List<NotificationChannel> channels) {
		for (NotificationChannel channel : channels)
			createNotificationChannel(channel);
	}

	public StatusBarNotification[] getActiveNotifications() {
		return new StatusBarNotification[0];
	}

	public synchronized NotificationChannel getNotificationChannel(String channelId) {
		return channels.get(channelId);
	}

	public synchronized NotificationChannel getNotificationChannel(String parentId, String conversationId) {
		if (parentId != null && conversationId != null) {
			for (NotificationChannel channel : channels.values()) {
				if (parentId.equals(channel.getParentChannelId()) && conversationId.equals(channel.getConversationId()))
					return channel;
			}
		}
		return channels.get(parentId);
	}
}
