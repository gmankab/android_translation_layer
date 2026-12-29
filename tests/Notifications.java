import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationChannelGroup;
import android.app.NotificationManager;
import android.app.Person;
import android.app.RemoteInput;
import android.content.Intent;
import android.content.pm.ShortcutManager;
import java.util.Arrays;

// Exercise the same channel checks and builder calls as a messaging client,
// without a Wayland display, D-Bus session or Android device.
class Notifications extends NotificationManager {
	private int shown;
	private String title;
	private String body;
	private String button;

	@Override protected long nativeInitBuilder() { return 1; }

	@Override protected void nativeAddAction(long builder, String label, int type, Intent intent) {
		assert button == null : "unexpected button " + label;
		button = label;
	}

	@Override protected void nativeShowNotification(long builder, int id, String title, String text,
	                                               String icon, boolean ongoing, int type, Intent intent) {
		shown++;
		this.title = title;
		body = text;
	}

	private void channels() {
		NotificationChannelGroup account = new NotificationChannelGroup("one", "Account");
		createNotificationChannelGroup(account);
		NotificationChannel parent = new NotificationChannel("messages", "Messages", 4);
		parent.setGroup(account.getId());
		parent.setVibrationPattern(new long[] {0, 100});
		parent.setSound(null, null);
		NotificationChannel muted = new NotificationChannel("custom", "Muted", IMPORTANCE_NONE);
		muted.setGroup(account.getId());
		muted.setConversationId(parent.getId(), "chat");
		createNotificationChannels(Arrays.asList(parent, muted));

		NotificationChannel channel = getNotificationChannel("messages", "another");
		assert channel.getImportance() == 4;
		assert channel.getId().equals("messages");
		assert channel.shouldVibrate() && channel.getVibrationPattern()[1] == 100;
		assert channel.getSound() == null;
		assert getNotificationChannelGroup("one").getChannels().size() == 2;
		assert getNotificationChannel("messages", "chat").getImportance() == IMPORTANCE_NONE;
		assert new ShortcutManager().getMaxShortcutCountPerActivity() == 0;
		notify(1, new Notification.Builder(null, "messages").setShortcutId("chat").build());
		assert shown == 0;
		deleteNotificationChannel("custom");
		assert getNotificationChannel("messages", "chat").getImportance() == 4;
	}

	private void message() {
		Person user = new Person.Builder().setName("Me").build();
		Person sender = new Person.Builder().setName("Sender").build();
		RemoteInput reply = new RemoteInput.Builder("reply").setEditChoicesBeforeSending(0).build();
		Notification.Action action = new Notification.Action.Builder(0, "Reply", null)
		    .addRemoteInput(reply).setSemanticAction(1).setContextual(false)
		    .setAuthenticationRequired(false).setEmphasisHint(0).setStyleHint(0).build();
		assert action.getRemoteInputs()[0].getResultKey().equals("reply");
		Notification.Builder builder = new Notification.Builder(null, "messages")
		    .setGroup("one").addPerson(sender).setExtras(null)
		    .setAllowSystemGeneratedContextualActions(false).setBubbleMetadata(null)
		    .setShortCriticalText(null).addAction(action)
		    .addAction(new Notification.Action.Builder(0, "Read", null).build());
		new Notification.MessagingStyle(user)
		    .addMessage(new Notification.MessagingStyle.Message("Earlier", 1, sender))
		    .addMessage(new Notification.MessagingStyle.Message("Latest", 2, sender))
		    .setBuilder(builder);
		Notification message = builder.build();
		assert message.getGroup().equals("one") && message.getChannelId().equals("messages");
		assert message.extras != null;
		notify(2, message);
		assert shown == 1 && title.equals("Sender") && body.equals("Latest");
		assert button.equals("Read");
		button = null;
		notify(3, builder.setContentTitle("Chat").setContentText("Hidden preview").build());
		assert title.equals("Chat") && body.equals("Hidden preview");
	}

	public static void main(String[] args) {
		Notifications app = new Notifications();
		app.channels();
		app.message();
		app.deleteNotificationChannelGroup("one");
		assert app.getNotificationChannels().isEmpty();
		assert app.getNotificationChannelGroups().isEmpty();
	}
}
