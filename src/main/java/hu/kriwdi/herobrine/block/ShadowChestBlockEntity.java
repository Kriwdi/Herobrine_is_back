package hu.kriwdi.herobrine.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
		this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
		this.ownerName = input.getStringOr("OwnerName", "?");
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		if (owner != null) output.store("Owner", UUIDUtil.CODEC, owner);
		output.putString("OwnerName", ownerName);
	}
}
