package hu.kriwdi.herobrine.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

public class ShadowChestBlockEntity extends BaseContainerBlockEntity {
	private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
	private UUID owner;
	private String ownerName = "?";

	public ShadowChestBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.SHADOW_CHEST_ENTITY, pos, state);
	}

	public void setOwner(UUID id, String name) {
		this.owner = id;
		this.ownerName = name;
		this.setChanged();
	}

	public boolean isOwner(Player player) {
		return owner == null || owner.equals(player.getUUID());
	}

	public boolean canBreak(Player player) {
		return isOwner(player);
	}

	public String ownerName() {
		return ownerName;
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.herobrine.shadow_chest");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return ChestMenu.threeRows(id, inventory, this);
	}

	@Override
	public int getContainerSize() {
		return 27;
	}

	/** Tölcsér és más automatika nem veheti ki a tartalmát. */
	@Override
	public boolean canTakeItem(Container target, int slot, ItemStack stack) {
		return false;
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(tag, this.items, registries);
		this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
		this.ownerName = tag.contains("OwnerName") ? tag.getString("OwnerName") : "?";
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, this.items, registries);
		if (owner != null) tag.putUUID("Owner", owner);
		tag.putString("OwnerName", ownerName);
	}
}
