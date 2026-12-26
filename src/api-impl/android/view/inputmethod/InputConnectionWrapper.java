package android.view.inputmethod;

import android.os.Bundle;
import android.view.KeyEvent;

public class InputConnectionWrapper implements InputConnection {
	private InputConnection target;
	private final boolean mutable;

	// An editor can wrap a missing connection when GTK handles text input.
	public InputConnectionWrapper(InputConnection target, boolean mutable) {
		this.target = target;
		this.mutable = mutable;
	}

	public void setTarget(InputConnection target) {
		if (this.target != null && !mutable)
			throw new SecurityException("Cannot replace an immutable input connection");
		this.target = target;
	}

	@Override
	public CharSequence getTextBeforeCursor(int n, int flags) {
		return target == null ? null : target.getTextBeforeCursor(n, flags);
	}

	@Override
	public CharSequence getTextAfterCursor(int n, int flags) {
		return target == null ? null : target.getTextAfterCursor(n, flags);
	}

	@Override
	public CharSequence getSelectedText(int flags) {
		return target == null ? null : target.getSelectedText(flags);
	}

	@Override
	public int getCursorCapsMode(int reqModes) {
		return target == null ? 0 : target.getCursorCapsMode(reqModes);
	}

	@Override
	public ExtractedText getExtractedText(ExtractedTextRequest request, int flags) {
		return target == null ? null : target.getExtractedText(request, flags);
	}

	@Override
	public boolean deleteSurroundingText(int beforeLength, int afterLength) {
		return target != null && target.deleteSurroundingText(beforeLength, afterLength);
	}

	@Override
	public boolean deleteSurroundingTextInCodePoints(int beforeLength, int afterLength) {
		return target != null && target.deleteSurroundingTextInCodePoints(beforeLength, afterLength);
	}

	@Override
	public boolean setComposingText(CharSequence text, int newCursorPosition) {
		return target != null && target.setComposingText(text, newCursorPosition);
	}

	@Override
	public boolean setComposingRegion(int start, int end) {
		return target != null && target.setComposingRegion(start, end);
	}

	@Override
	public boolean finishComposingText() {
		return target != null && target.finishComposingText();
	}

	@Override
	public boolean commitText(CharSequence text, int newCursorPosition) {
		return target != null && target.commitText(text, newCursorPosition);
	}

	@Override
	public boolean commitCompletion(CompletionInfo text) {
		return target != null && target.commitCompletion(text);
	}

	@Override
	public boolean commitCorrection(CorrectionInfo correctionInfo) {
		return target != null && target.commitCorrection(correctionInfo);
	}

	@Override
	public boolean setSelection(int start, int end) {
		return target != null && target.setSelection(start, end);
	}

	@Override
	public boolean performEditorAction(int editorAction) {
		return target != null && target.performEditorAction(editorAction);
	}

	@Override
	public boolean performContextMenuAction(int id) {
		return target != null && target.performContextMenuAction(id);
	}

	@Override
	public boolean beginBatchEdit() {
		return target != null && target.beginBatchEdit();
	}

	@Override
	public boolean endBatchEdit() {
		return target != null && target.endBatchEdit();
	}

	@Override
	public boolean sendKeyEvent(KeyEvent event) {
		return target != null && target.sendKeyEvent(event);
	}

	@Override
	public boolean clearMetaKeyStates(int states) {
		return target != null && target.clearMetaKeyStates(states);
	}

	@Override
	public boolean reportFullscreenMode(boolean enabled) {
		return target != null && target.reportFullscreenMode(enabled);
	}

	@Override
	public boolean performPrivateCommand(String action, Bundle data) {
		return target != null && target.performPrivateCommand(action, data);
	}

	@Override
	public void closeConnection() {
		if (target != null)
			target.closeConnection();
	}
}
