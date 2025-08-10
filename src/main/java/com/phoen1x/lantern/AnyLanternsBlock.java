package com.phoen1x.lantern;

import com.phoen1x.AnyLanternsPort;
import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.factorytools.api.virtualentity.BlockModel;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import net.minecraft.block.*;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import xyz.nucleoid.packettweaker.PacketContext;

public class AnyLanternsBlock extends Block implements FactoryBlock {
    public static final BooleanProperty HANGING = Properties.HANGING;
    public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
    public static final EnumProperty<ModelType> MODEL_TYPE = EnumProperty.of("model_type", ModelType.class);

    private Model model;
    private final String blockId;

    public enum ModelType implements StringIdentifiable {
        STANDING("standing"),
        HANGING("hanging");

        private final String name;

        ModelType(String name) {
            this.name = name;
        }

        @Override
        public String asString() {
            return this.name;
        }
    }

    public AnyLanternsBlock(Settings settings, String blockId) {
        super(settings.nonOpaque().luminance(state -> 15));
        this.blockId = blockId;
        this.setDefaultState(this.stateManager.getDefaultState()
            .with(HANGING, false)
            .with(FACING, Direction.NORTH)
            .with(MODEL_TYPE, ModelType.STANDING));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(HANGING, FACING, MODEL_TYPE);
        super.appendProperties(builder);
    }

    @Override
    @Nullable
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        var world = ctx.getWorld();
        var pos = ctx.getBlockPos();
        var playerFacing = ctx.getHorizontalPlayerFacing().getOpposite();

        var hangingState = this.getDefaultState()
            .with(HANGING, true)
            .with(FACING, playerFacing)
            .with(MODEL_TYPE, ModelType.HANGING);
        if (ctx.getSide() == Direction.DOWN && hangingState.canPlaceAt(world, pos)) return hangingState;

        var standingState = this.getDefaultState()
            .with(HANGING, false)
            .with(FACING, playerFacing)
            .with(MODEL_TYPE, ModelType.STANDING);
        if (standingState.canPlaceAt(world, pos)) return standingState;

        return null;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        var modelType = state.get(MODEL_TYPE);
        if (modelType == ModelType.HANGING)
            return Block.sideCoversSmallSquare(world, pos.up(), Direction.DOWN);
        else
            return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView tickView, BlockPos pos,
                                                Direction direction, BlockPos neighborPos, BlockState neighborState, Random random) {
        if (!state.canPlaceAt(world, pos) && world instanceof World actualWorld) {
            actualWorld.scheduleBlockTick(pos, this, 1);
        }
        return super.getStateForNeighborUpdate(state, world, tickView, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (!this.canPlaceAt(state, world, pos)) {
            world.breakBlock(pos, true);
        }
    }

    @Override
    public BlockState getPolymerBreakEventBlockState(BlockState state, PacketContext context) {
        return Blocks.LANTERN.getDefaultState();
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        boolean isHanging = state.get(HANGING);
        return Blocks.LANTERN.getDefaultState().with(Properties.HANGING, isHanging);
    }

    @Override
    public @Nullable ElementHolder createElementHolder(ServerWorld world, BlockPos pos, BlockState initialBlockState) {
        model = new Model(initialBlockState);
        return model;
    }

    @Override
    public boolean tickElementHolder(ServerWorld world, BlockPos pos, BlockState initialBlockState) {
        if (model != null) model.tick();
        return true;
    }

    public class Model extends BlockModel {
        public ItemDisplayElement lantern;

        public Model(BlockState state) {
            init(state);
        }

        public void init(BlockState state) {
            var modelType = state.get(MODEL_TYPE);

            String modelPath;
            if (modelType == ModelType.HANGING) {
                modelPath = "block/" + blockId.replace("_lantern", "_hanging_lantern");
            } else {
                modelPath = "block/" + blockId;
            }

            var itemStack = ItemDisplayElementUtil.getModel(Identifier.of(AnyLanternsPort.MOD_ID, modelPath));
            this.lantern = ItemDisplayElementUtil.createSimple(itemStack);
            this.lantern.setTranslation(new Vector3f(0f, 0.146f, 0f));
            this.lantern.setScale(new Vector3f(1.3f));
            this.addElement(lantern);
        }
    }
}
