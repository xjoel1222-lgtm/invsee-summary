package de.invsee.summary;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;

/** Schieberegler für ganze Zahlen von min bis max. */
public class ColorSlider extends SliderWidget {
	private final int min, max;
	private final IntFunction<String> label;
	private final IntConsumer onChange;

	public ColorSlider(int x, int y, int width, int min, int max, int start, IntFunction<String> label,
			IntConsumer onChange) {
		super(x, y, width, 20, Text.empty(), (start - min) / (double) (max - min));
		this.min = min;
		this.max = max;
		this.label = label;
		this.onChange = onChange;
		updateMessage();
	}

	private int number() {
		return (int) Math.round(min + value * (max - min));
	}

	@Override
	protected void updateMessage() {
		setMessage(Text.literal(label.apply(number())));
	}

	@Override
	protected void applyValue() {
		onChange.accept(number());
	}
}
