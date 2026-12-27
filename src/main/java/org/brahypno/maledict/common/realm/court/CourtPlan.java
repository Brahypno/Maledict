package org.brahypno.maledict.common.realm.court;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.Random;

import static net.minecraft.world.level.block.Blocks.*;

// Build the same immutable plan for every chunk, independent of decoration order.
final class CourtPlan {
    static final CourtPlan INSTANCE = new CourtPlan();
    private final BlockState[][][] blocks = new BlockState[65][81][28];
    private final Random rand = new Random(125);
    private final Block salt = MaledictBlocks.PALE_SALT_CRUST.get();
    private final Block stone = MaledictBlocks.BLIGHTED_SANDSTONE.get();
    private final Block brick = POLISHED_BLACKSTONE_BRICKS;
    private final Block edge = POLISHED_BLACKSTONE;
    private final Block trim = CHISELED_POLISHED_BLACKSTONE;

    BlockState at(int x, int y, int z) {
        BlockState state = blocks[x+32][z+40][y+2];
        return state == null ? AIR.defaultBlockState() : state;
    }

    private void put(int x, int y, int z, Block block) {
        put(x, y, z, block.defaultBlockState());
    }

    private void put(int x, int y, int z, BlockState state) {
        blocks[x+32][z+40][y+2] = state;
    }

    private void fill(int x, int y, int z, int endX, int endY, int endZ, Block block) {
        for (int i=x; i<=endX; i++)
            for (int k=z; k<=endZ; k++)
                for (int j=y; j<=endY; j++) put(i,j,k,block);
    }

    private void pillar(int x, int z, int base, int top, boolean broken) {
        fill(x-1,base,z-1,x+1,base+1,z+1,edge);
        put(x,base+1,z+1,trim);
        for (int i=-1; i<=1; i++) {
            int h = broken ? base+rand.nextInt(3)+2 : top-2;
            fill(x+i,base+2,z,x+i,h,z,stone);
            fill(x,base+2,z+i,x,h,z+i,stone);
        }
        if (broken) return;
        fill(x-1,top-1,z-1,x+1,top-1,z+1,stone);
        fill(x-2,top,z-2,x+2,top,z+2,edge);
    }

    private CourtPlan() {
        for (int x=-32; x<=32; x++) for (int z=-40; z<=40; z++) {
            fill(x,-2,z,x,-1,z,brick);
            double radius = Math.hypot(x,z);
            if (Math.abs(radius-10)<0.48 && (z<0 || Math.abs(x)>2)) put(x,-1,z,salt);
            else if (Math.abs(radius-12)<0.45 || Math.abs(x)==19 || z==21) put(x,-1,z,edge);
            else if (rand.nextInt(12)==0) put(x,-1,z,CRACKED_POLISHED_BLACKSTONE_BRICKS);
            if (z<=-11 && z>=-15 && (x==0 || Math.abs(x)==-z-6)) put(x,-1,z,YELLOW_CONCRETE);
        }
        fill(-32,0,23,32,8,40,brick);
        fill(-32,9,23,32,9,40,salt);
        for (int i=0; i<18; i++) {
            int h = i/2;
            fill(-7,h,23+i,7,10,23+i,AIR);
            for(int x=-7;x<=7;x++) {
                if(i%2==1) put(x,h,23+i,
                        POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));
                else put(x,h-1,23+i,edge);
            }
            for(int side : new int[]{-8,8}) {
                fill(side,h+1,23+i,side,10,23+i,AIR);
                put(side,h,23+i,edge);
            }
        }
        for (int side : new int[]{-1,1}) {
            int x = side*22;
            fill(side*31-1,0,-40,side*31+1,9,22,brick);
            fill(x-2,9,-21,x+2,10,22,brick);
            fill(side*27-3,9,-21,side*27+3,10,22,brick);
            for (int z=-16;z<=20;z+=6) {
                pillar(x,z,0,8,side<0 ? z==8 || z==2 || z==-10 : z==-4 || z==14);
                put(side*20,9,z,YELLOW_CONCRETE);
                put(side*20,10,z,trim);
                put(side*28,8,z,SHROOMLIGHT);
            }
            for(int z=-20;z<=22;z++) {
                for(int dx=24+(int)(3*Math.sin(z*.35+side))+rand.nextInt(3);dx<=32;dx++)
                    put(side*dx,dx>30 ? 10 : 11,z,salt);
            }
            for(int z: new int[]{22,-19}) {
                fill(x-2,0,z-2,x+2,10,z+2,brick);
                fill(x-2,10,z-2,x+2,10,z+2,edge);
                put(x-side*2,5,z,YELLOW_CONCRETE);
            }
        }
        for(int i=0;i<7;i++) {
            int x=-22+i, z=6+i;
            fill(x,0,z,x+1,1,z+1,stone);
            put(x,0,z-1,stone);
        }
        temple();
        weather();
        caches();
    }

    private void temple() {
        fill(-29,0,-40,29,1,-20,brick);
        fill(-19,0,-19,19,0,-18,edge);
        fill(-29,0,-40,29,10,-39,brick);
        for(int side:new int[]{-1,1}) {
            fill(side*27-2,0,-40,side*27+2,11,-21,brick);
            fill(side*15-10,2,-28,side*15+10,13,-27,brick);
            for(int x:new int[]{5,12,19}) pillar(x*side,-22,2,13,false);
            for(int x:new int[]{6,13,20}) {
                fill(x*side,2,-26,x*side,12,-26,edge);
                put(x*side,7,-26,SHROOMLIGHT);
            }
        }
        fill(-25,11,-40,25,12,-28,brick);
        fill(-25,12,-28,25,14,-25,brick);
        fill(-24,14,-25,24,15,-20,brick);
        fill(-25,16,-26,25,16,-19,edge);
        for(int x=-24;x<=24;x++) {
            put(x,14,-20,x%4==0 ? YELLOW_CONCRETE : trim);
            int h=17+(24-Math.abs(x))/3;
            if(Math.abs(x)<5) h = switch(Math.abs(x)) {
                case 0 -> 22; case 1,2 -> 17; default -> 19;
            };
            fill(x,17,-24,x,h,-20,brick);
            put(x,h,-19,stone);
            if (Math.abs(x)>5) put(x,h-1,-20,YELLOW_CONCRETE);
        }
        for(int x=-20;x<=20;x+=5) {
            put(x,10,-37,SHROOMLIGHT);
            put(x,10,-30,SHROOMLIGHT);
        }
        fill(-3,1,-37,3,1,-34,salt);
        fill(-2,1,-36,2,1,-35,edge);
    }

    private void weather() {
        // Tear away the lintels above snapped columns. The remaining roof rests on the back wall.
        for (int[] breach : new int[][]{{-1,5,7},{-1,-10,3},{1,-4,5},{1,14,3}}) {
            int side=breach[0], mid=breach[1], span=breach[2];
            for (int dz=-span;dz<=span;dz++) {
                int depth=3+(int)(6*(1-Math.abs(dz)/(double)span))+rand.nextInt(2);
                for (int dx=20;dx<20+depth;dx++)
                    fill(side*dx,8,mid+dz,side*dx,11,mid+dz,AIR);
                for(int dx=13;dx<=25;dx++) {
                    int z=mid+dz;
                    if (Math.abs(z-2)<=1 && Math.abs(dx-17)<=1) continue;
                    if (rand.nextInt(12)>=depth-Math.abs(dx-20)) continue;
                    int x=side*dx;
                    if (!at(x,0,z).isAir()) continue;
                    put(x,0,z,switch(rand.nextInt(6)) {
                        case 0 -> stone;
                        case 1 -> salt;
                        case 2 -> CRACKED_POLISHED_BLACKSTONE_BRICKS;
                        default -> COBBLED_DEEPSLATE_SLAB;
                    });
                }
            }
        }
        // Fallen shafts, separated at their joints.
        for(int i=0;i<7;i++) {
            if(i==4) continue;
            int x=21-i, z=-5-i/2;
            fill(x,0,z-1,x,0,z+1,stone);
            put(x,1,z,i==0 || i==6 ? trim : stone);
        }
        for(int side : new int[]{-1,1}) {
            for(int dx=9;dx<=32;dx++) for(int z=23;z<=40;z++) {
                int x=side*dx;
                double drift=1.2*Math.sin(x*.38+z*.21)+Math.cos(z*.56)+rand.nextDouble()*.7;
                int h=(int)Math.floor(drift)+9;
                if (z>=38) h=8+rand.nextInt(2);
                fill(x,h+1,z,x,11,z,AIR);
                fill(x,Math.min(h,8),z,x,h,z,h<9 && rand.nextBoolean() ? stone : salt);
            }
            // The buried ends of the stairs have spilled down into the court.
            for(int dx=9;dx<=20;dx++) for(int z=16;z<=22;z++) {
                int height=4-(22-z)-Math.abs(dx-(side<0?14:17))/2+rand.nextInt(3);
                if(height>0) {
                    fill(side*dx,0,z,side*dx,height-1,z,stone);
                    put(side*dx,height-1,z,salt);
                }
            }
        }
        // Branching seams stay flush near the combat circle.
        for(int[] seam:new int[][]{{-19,8,1,-1,14},{-12,4,1,1,6},{19,-6,-1,1,13},
                {14,-3,-1,-1,7},{-16,-16,1,1,9},{15,19,-1,-1,12},{7,15,-1,1,6}}) {
            int z=seam[1];
            for (int i=0;i<seam[4];i++) {
                int x=seam[0]+i*seam[2];
                put(x,-1,z,BLACK_CONCRETE);
                put(x,-1,z+1,CRACKED_POLISHED_BLACKSTONE_BRICKS);
                if (rand.nextBoolean()) {
                    z+=seam[3];
                    put(x,-1,z,Math.hypot(x,z)>13 ? BLACKSTONE_SLAB : BLACK_CONCRETE);
                }
            }
        }
    }

    private void caches() {
        // West recess, screened by the broken colonnade.
        fill(-31,0,10,-27,4,16,AIR);
        fill(-31,0,9,-26,5,9,brick);
        fill(-31,0,17,-26,5,17,brick);
        fill(-27,0,10,-26,5,14,brick);
        fill(-31,5,10,-26,5,16,brick);
        put(-30,5,13,SHROOMLIGHT);
        fill(-31,0,10,-28,2,10,stone);
        fill(-31,0,11,-28,0,11,edge);
        put(-31,1,11,trim);
        put(-29,1,11,stone);
        put(-28,0,12,BLACKSTONE_SLAB);
        put(-31,0,13,salt);
        // A single visible offering set into the remains of the central dais.
        fill(-4,2,-38,4,2,-35,edge);
        fill(-3,3,-38,3,3,-36,stone);
        fill(-2,4,-38,2,5,-38,trim);
        for(int side:new int[]{-1,1}) {
            fill(3*side,3,-37,3*side,5,-37,edge);
            put(3*side,6,-37,LANTERN);
            put(2*side,3,-36,trim);
            put(side,3,-36,POLISHED_BLACKSTONE_BRICK_SLAB);
            put(2*side,2,-35,YELLOW_CONCRETE);
        }
        // Two floors behind the north return wall. East steps rise to the cache roof.
        fill(14,2,-38,14,6,-32,brick);
        fill(14,2,-32,21,6,-32,brick);
        fill(14,6,-38,23,6,-32,edge);
        fill(22,6,-35,23,6,-32,AIR);
        put(18,5,-37,SHROOMLIGHT);
        for(int i=0;i<5;i++) {
            fill(22,2,-30-i,23,2+i,-30-i,brick);
            for(int x=22;x<=23;x++)
                put(x,2+i,-30-i,POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState());
        }
        fill(22,6,-36,23,6,-35,edge);
        fill(15,7,-38,18,7,-37,stone);
        fill(18,7,-37,18,8,-35,brick);
        put(18,9,-36,trim);
        put(15,7,-36,stone);
        put(17,7,-36,BLACKSTONE_SLAB);
        put(16,7,-37,trim);
        put(15,7,-35,POLISHED_BLACKSTONE_BRICK_SLAB);
        fill(14,7,-32,21,7,-32,brick);
        fill(14,7,-38,14,7,-32,brick);
        var chest = CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        for (var cache : CourtCache.values()) {
            var p = cache.offset;
            put(p.getX(), p.getY(), p.getZ(), chest);
        }
    }

}
