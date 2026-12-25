package com.example.militarymod.item;

import com.example.militarymod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class StructureKitItem extends Item {
    public enum Structure { WATCHTOWER, BUNKER, CHECKPOINT, ROAD, BRIDGE }
    private final Structure structure;

    public StructureKitItem(Properties properties, Structure structure) {
        super(properties.stacksTo(1));
        this.structure = structure;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger()) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            Direction facing = player.getDirection();
            BlockPos origin = player.blockPosition()
                    .relative(facing, 3);
            boolean enoughRoom = structure == Structure.ROAD ? hasRoadRoom(level, origin, facing)
                    : structure == Structure.BRIDGE ? hasBridgeRoom(level, origin, facing) : hasRoom(level, origin);
            if (!enoughRoom) {
                player.displayClientMessage(new net.minecraft.network.chat.TextComponent("NOT ENOUGH CLEAR SPACE FOR THIS STRUCTURE"), true);
                return InteractionResultHolder.fail(stack);
            }
            if (structure == Structure.WATCHTOWER) {
                buildWatchtower(level, origin, facing);
                var turret=ModEntities.DSHK_TURRET.get().create(level);
                if(turret!=null) { turret.moveTo(origin.getX()+0.5D,origin.getY()+7.0D,origin.getZ()+0.5D,player.getYRot(),0.0F); level.addFreshEntity(turret); }
            }
            else if (structure == Structure.BUNKER) buildBunker(level, origin, facing);
            else if (structure == Structure.CHECKPOINT) buildCheckpoint(level, origin, facing);
            else if (structure == Structure.BRIDGE) buildBridge(level, origin, facing);
            else buildRoad(level, origin, facing);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.displayClientMessage(new net.minecraft.network.chat.TextComponent("FIELD STRUCTURE DEPLOYED"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static boolean hasRoom(Level level, BlockPos origin) {
        for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) for (int y=0;y<=8;y++) {
            BlockPos p=origin.offset(x,y,z);
            if (y==0) continue;
            if (!level.getBlockState(p).getMaterial().isReplaceable()) return false;
        }
        return true;
    }

    private static boolean hasBridgeRoom(Level level, BlockPos origin, Direction facing) {
        for (int x=-5;x<=5;x++) for (int z=-16;z<=16;z++) for (int y=1;y<=4;y++) {
            if (!level.getBlockState(at(origin,facing,x,y,z)).getMaterial().isReplaceable()) return false;
        }
        return true;
    }

    private static boolean hasRoadRoom(Level level, BlockPos origin, Direction facing) {
        for (int x=-9;x<=9;x++) for (int z=-23;z<=23;z++) for (int y=1;y<=7;y++) {
            BlockPos p=at(origin,facing,x,y,z);
            if (!level.getBlockState(p).getMaterial().isReplaceable()) return false;
        }
        return true;
    }

    private static BlockPos at(BlockPos o, Direction f, int right, int up, int forward) {
        Direction r=f.getClockWise();
        return o.relative(r,right).relative(f,forward).above(up);
    }
    private static void put(Level l, BlockPos p, BlockState s) { l.setBlock(p,s,3); }

    private static void buildWatchtower(Level l, BlockPos o, Direction f) {
        // Four reinforced legs, an elevated deck and a guarded observation platform.
        for(int x : new int[]{-2,2}) for(int z : new int[]{-2,2}) {
            for(int y=0;y<=5;y++) put(l,at(o,f,x,y,z),Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
            put(l,at(o,f,x,6,z),Blocks.SPRUCE_FENCE.defaultBlockState());
        }
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
            put(l,at(o,f,x,5,z),Blocks.SPRUCE_PLANKS.defaultBlockState());
            if(Math.abs(x)==2 || Math.abs(z)==2) {
                if(!(x==0 && z==-2)) put(l,at(o,f,x,6,z),Blocks.SPRUCE_FENCE.defaultBlockState());
            }
        }
        // Ladder on the rear-facing side.
        Direction ladderFacing=f.getOpposite();
        for(int y=1;y<=5;y++) put(l,at(o,f,0,y,-2),Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,ladderFacing));
        // Raised gun platform and a block-built heavy machine-gun silhouette.
        put(l,at(o,f,0,6,0),Blocks.POLISHED_ANDESITE.defaultBlockState());
        put(l,at(o,f,0,7,0),Blocks.IRON_BARS.defaultBlockState());
        put(l,at(o,f,0,7,1),Blocks.DEEPSLATE_TILE_WALL.defaultBlockState());
        put(l,at(o,f,0,7,2),Blocks.IRON_BARS.defaultBlockState());
        put(l,at(o,f,-1,7,0),Blocks.IRON_BARS.defaultBlockState());
        put(l,at(o,f,1,7,0),Blocks.IRON_BARS.defaultBlockState());
        put(l,at(o,f,-2,7,-2),Blocks.LANTERN.defaultBlockState());
        put(l,at(o,f,2,7,-2),Blocks.LANTERN.defaultBlockState());
        for(int x=-2;x<=2;x++) put(l,at(o,f,x,8,2),Blocks.DARK_OAK_SLAB.defaultBlockState());
    }

    private static void buildBunker(Level l, BlockPos o, Direction f) {
        for(int x=-4;x<=4;x++) for(int z=-3;z<=3;z++) {
            put(l,at(o,f,x,0,z),Blocks.COARSE_DIRT.defaultBlockState());
            if(Math.abs(x)==4 || Math.abs(z)==3) {
                for(int y=1;y<=2;y++) put(l,at(o,f,x,y,z),Blocks.COBBLESTONE_WALL.defaultBlockState());
                put(l,at(o,f,x,3,z),Blocks.HAY_BLOCK.defaultBlockState());
            }
        }
        // Sandbag parapets, firing bays and a covered command nook.
        for(int x=-3;x<=3;x++) {
            put(l,at(o,f,x,1,-2),Blocks.HAY_BLOCK.defaultBlockState());
            put(l,at(o,f,x,1,2),Blocks.HAY_BLOCK.defaultBlockState());
        }
        for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++)
            put(l,at(o,f,x,2,z),Blocks.SPRUCE_PLANKS.defaultBlockState());
        put(l,at(o,f,-2,2,-1),Blocks.LANTERN.defaultBlockState());
        put(l,at(o,f,2,2,-1),Blocks.LANTERN.defaultBlockState());
        put(l,at(o,f,0,1,0),Blocks.CRAFTING_TABLE.defaultBlockState());
    }

    private static void buildRoad(Level l, BlockPos o, Direction f) {
        // Four-lane boulevard with sidewalks, curbs, broken lane markings, crosswalks and street lamps.
        for(int z=-23;z<=23;z++) {
            for(int x=-5;x<=5;x++) put(l,at(o,f,x,0,z),Blocks.GRAY_CONCRETE.defaultBlockState());
            for(int side : new int[]{-6,6}) put(l,at(o,f,side,0,z),Blocks.STONE_BRICK_SLAB.defaultBlockState());
            for(int side : new int[]{-7,7}) put(l,at(o,f,side,0,z),Blocks.STONE_BRICKS.defaultBlockState());
            for(int side : new int[]{-8,8}) put(l,at(o,f,side,0,z),Blocks.GRASS_BLOCK.defaultBlockState());
            if(z%5==0) for(int x : new int[]{-3,-1,1,3}) put(l,at(o,f,x,1,z),Blocks.WHITE_CONCRETE.defaultBlockState());
            put(l,at(o,f,0,1,z),Blocks.YELLOW_CONCRETE.defaultBlockState());
            if(z%2==0) put(l,at(o,f,0,2,z),Blocks.YELLOW_CONCRETE.defaultBlockState());
            if(z%12==0) for(int side : new int[]{-8,8}) {
                put(l,at(o,f,side,1,z),Blocks.IRON_BARS.defaultBlockState());
                put(l,at(o,f,side,2,z),Blocks.IRON_BARS.defaultBlockState());
                put(l,at(o,f,side,3,z),Blocks.IRON_BARS.defaultBlockState());
                put(l,at(o,f,side,4,z),Blocks.LANTERN.defaultBlockState());
                put(l,at(o,f,side,5,z),Blocks.IRON_BARS.defaultBlockState());
            }
        }
        for(int z : new int[]{-22,22}) for(int x=-5;x<=5;x+=2)
            for(int dz=0;dz<=1;dz++) put(l,at(o,f,x,1,z+dz),Blocks.WHITE_CONCRETE.defaultBlockState());
        for(int z=-20;z<=20;z+=8) for(int side : new int[]{-7,7})
            put(l,at(o,f,side,1,z),Blocks.IRON_TRAPDOOR.defaultBlockState());
    }

    private static void buildBridge(Level l, BlockPos o, Direction f) {
        // Modular 33-block bridge deck with guard rails, support piers and night lighting.
        for (int z=-16;z<=16;z++) {
            for (int x=-4;x<=4;x++) put(l,at(o,f,x,0,z),Blocks.GRAY_CONCRETE.defaultBlockState());
            for (int side : new int[]{-5,5}) {
                put(l,at(o,f,side,0,z),Blocks.STONE_BRICKS.defaultBlockState());
                put(l,at(o,f,side,1,z),Blocks.IRON_BARS.defaultBlockState());
                put(l,at(o,f,side,2,z),Blocks.IRON_BARS.defaultBlockState());
            }
            if (z % 4 == 0) {
                put(l,at(o,f,0,1,z),Blocks.WHITE_CONCRETE.defaultBlockState());
            }
        }
        for (int z : new int[]{-14,-6,2,10}) {
            for (int x : new int[]{-4,4}) {
                for (int y=-4;y<0;y++) put(l,at(o,f,x,y,z),Blocks.STONE_BRICKS.defaultBlockState());
            }
        }
        for (int z : new int[]{-12,0,12}) for (int side : new int[]{-5,5}) {
            put(l,at(o,f,side,3,z),Blocks.IRON_BARS.defaultBlockState());
            put(l,at(o,f,side,4,z),Blocks.LANTERN.defaultBlockState());
        }
        for (int z : new int[]{-16,16}) for (int x=-4;x<=4;x++) {
            put(l,at(o,f,x,1,z),Blocks.POLISHED_ANDESITE.defaultBlockState());
        }
    }

    private static void buildCheckpoint(Level l, BlockPos o, Direction f) {
        for(int side : new int[]{-4,4}) {
            for(int y=0;y<=4;y++) put(l,at(o,f,side,y,0),Blocks.STONE_BRICKS.defaultBlockState());
            put(l,at(o,f,side,5,0),Blocks.REDSTONE_LAMP.defaultBlockState());
            put(l,at(o,f,side,6,0),Blocks.LANTERN.defaultBlockState());
            for(int z=-1;z<=1;z++) put(l,at(o,f,side,2,z),Blocks.POLISHED_ANDESITE.defaultBlockState());
        }
        for(int x=-3;x<=3;x++) {
            put(l,at(o,f,x,1,0),Blocks.IRON_BARS.defaultBlockState());
            put(l,at(o,f,x,2,0),Blocks.IRON_BARS.defaultBlockState());
        }
        // Road deck, barriers and a small guard booth.
        for(int x=-3;x<=3;x++) for(int z=-2;z<=2;z++)
            put(l,at(o,f,x,0,z),Blocks.POLISHED_ANDESITE.defaultBlockState());
        for(int y=0;y<=2;y++) for(int z=-2;z<=2;z++)
            put(l,at(o,f,-6,y,z),Blocks.STONE_BRICKS.defaultBlockState());
        for(int x=-6;x<=-4;x++) put(l,at(o,f,x,3,-2),Blocks.SPRUCE_PLANKS.defaultBlockState());
        put(l,at(o,f,-5,3,0),Blocks.LANTERN.defaultBlockState());
        put(l,at(o,f,0,3,0),Blocks.CHAIN.defaultBlockState());
    }
}
