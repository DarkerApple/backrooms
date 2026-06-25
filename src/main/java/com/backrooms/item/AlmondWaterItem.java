package com.backrooms.item;

import com.backrooms.world.BackroomsTravel;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Drinking Almond Water thins the boundary of reality: in the overworld it drops
 * you into Level 0, and inside the Backrooms it carries you one level deeper.
 */
public class AlmondWaterItem extends Item {
    public AlmondWaterItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(stack);
        }
        if (user instanceof ServerPlayerEntity player) {
            // SoundEvents constants are RegistryEntry<SoundEvent> in 1.20.1, so use the
            // coordinate-based overload that accepts a RegistryEntry.
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 0.6f, 1.1f);
            BackroomsTravel.drinkAlmondWater(player);

            if (!player.isCreative()) {
                stack.decrement(1);
                ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                if (stack.isEmpty()) {
                    return TypedActionResult.consume(bottle);
                }
                if (!player.getInventory().insertStack(bottle)) {
                    player.dropItem(bottle, false);
                }
            }
        }
        return TypedActionResult.consume(stack);
    }
}
