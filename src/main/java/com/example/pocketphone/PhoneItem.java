package com.example.pocketphone;

import com.example.pocketphone.client.PhoneOpener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Right-click to open the phone. use() runs on both sides; only the client opens the screen. */
public class PhoneItem extends Item {
	public PhoneItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			PhoneOpener.open();
		}
		return InteractionResult.SUCCESS;
	}
}
