package org.brahypno.maledict.compat.irons;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import static java.lang.Math.*;
import static org.brahypno.maledict.compat.irons.CrownClient.*;

final class CrownRender {
    private static final double TAU = 2 * PI;
    private static final int GOLD = 0xffca72, PALE = 0xfff5cf, ICE = 0x86ddff;
    // Each pair traces one edge on a 3 by 3 rune grid.
    private static final String[] RUNES = {"13753148","17464828","04244847","13575318","345417","06782846","173548","06424828"};
    private final PoseStack pose;
    private BufferBuilder out;
    private final Vec3 camera;
    private float fade = 1;

    private CrownRender(RenderLevelStageEvent e) {
        pose = e.getPoseStack();
        camera = e.getCamera().getPosition();
    }

    static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ACTIVE.isEmpty() && EFFECTS.isEmpty() && DOMAINS.isEmpty()) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var r = new CrownRender(e);
        float dt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        r.out = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        try {
            if (!DOMAINS.isEmpty()) {
                RenderSystem.defaultBlendFunc();
                for (var field : DOMAINS.values()) r.domain(field, dt);
                r.flush();
                RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                r.out = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            }
            r.fade = 1;
            ACTIVE.forEach((id, s) -> {
                if (s.age >= 56) return;
                if (!(mc.level.getEntity(id) instanceof net.minecraft.world.entity.player.Player p) || p.isInvisible()) return;
                var pos = p.getPosition(dt);
                if (pos.distanceToSqr(r.camera) > 4096) return;
                r.fade = min(1, min((s.age+dt)/6, s.left/12f));
                r.at(pos);
                boolean self = p == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
                double t = s.age + dt;
                if (!self && t > 5) {
                    r.pose.pushPose();
                    r.pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(dt, p.yBodyRotO, p.yBodyRot)));
                    r.pose.translate(0, 1.34 + .04 * sin(t*.09), -.49);
                    r.crown(s.view, t - 5);
                    r.pose.popPose();
                }
                r.pose.popPose();
            });
            for (var f : EFFECTS) r.effect(f, dt);
            r.fade = 1;
            for (var entity : mc.level.entitiesForRendering()) {
                if (entity instanceof Mirage m) r.mirage(m, dt);
            }
            r.flush();
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    // Facets are solid against the sky, unlike the additive light of the crown.
    private void facet(double x, double y, double w, double h, double skew, int color, double alpha) {
        var matrix = pose.last().pose();
        vertex(matrix, x-skew, y+h, 0, color, alpha);
        vertex(matrix, x+w, y+.09*h, 0, color, alpha);
        vertex(matrix, x+skew, y-h, 0, color, alpha);
        vertex(matrix, x-w, y-.09*h, 0, color, alpha);
    }

    private void domain(CrownPackets.Domain field, float dt) {
        var owner = Minecraft.getInstance().level.getEntity(field.owner());
        boolean casting = field.radius() == 0;
        if (casting && owner == null) return;
        double age = casting ? 40 - field.left() + dt : (field.radius()/2 + 1)*20 - field.left() + dt;
        double rise = casting ? max(.05, min(1, age/40)) : 1;
        double open = casting ? 0 : min(1, max(0, age/8));
        Vec3 center = casting ? owner.getPosition(dt) : field.center();
        at(center.add(0, 2.35 + rise * 1.35 + open * .65, 0));
        billboard();
        pose.mulPose(Axis.ZP.rotationDegrees(-13));
        double h = .22 + rise * 1.12 + open * .44;
        double w = .05 + open * .43;
        // A slit of negative space opens between two banks of broken, gilded plates.
        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i < 6; i++) {
                double q = i / 6.0;
                double x = side * (w + .17 + q * (1.14 + open * .7)) * rise;
                double y = (.5 - q) * .46 * side;
                double length = h * (1 - .81*q) * (i % 2 == 0 ? 1 : .74);
                double skew = -side * length * (.15 + q * .68);
                facet(x, y, .185 * rise, length, skew, i%2 == 0 ? 0x100c20 : 0x271b36, .97);
                line(x-skew, y+length, x+side*.18*rise, y, .027, GOLD, .96);
                line(x+skew, y-length, x-side*.18*rise, y, .013, 0xe6c3ff, .92);
            }
        }
        facet(0, 0, w+.06, h+.09, 0, GOLD, 1);
        facet(0, 0, w, h, 0, 0x0d0819, 1);
        facet(0, 0, w*.38, h*.67, 0, PALE, 1);
        facet(0, 0, w*.19, h*.52, 0, 0x27162d, 1);
        pose.popPose();
        if (casting) return;

        // Fixed, uneven cuts at the boundary. No orbit or clock motion during stasis.
        for (int n = 0; n < 58; n++) {
            double a = n * 2.399963;
            double y = .06 + .84 * ((n * 37) % 59) / 59.;
            double r = sqrt(1-y*y);
            double reach = field.radius() * (.55 + .45 * open);
            at(center.add(cos(a)*r*reach, reach*y, sin(a)*r*reach));
            billboard();
            double height = (.26 + .68 * pow(cos(n*16), 4)) * open;
            double skew = height * sin(n*7) * .55;
            facet(0, 0, .095, height, skew, 0x211831, .89);
            line(-skew, height, .095, 0, .026, GOLD, .96);
            line(-.095, 0, skew, -height, .018, PALE, .86);
            pose.popPose();
        }
        for (var e : STOPPED) {
            if (e.distanceToSqr(center) > field.radius()*field.radius()+1) continue;
            at(e.getBoundingBox().getCenter());
            billboard();
            if (e instanceof net.minecraft.world.entity.projectile.Projectile) {
                for (int i = 0; i < 3; i++)
                    line(-.16 + i*.11, -.14, -.06 + i*.11, .14, .019, PALE, .88);
            } else {
                double size = e.getBbHeight()*.5;
                for (int sign : new int[]{-1, 1}) {
                    double x = sign * (e.getBbWidth()*.5 + .12);
                    facet(x, .18*sign, .046, size*.68, -.05, 0x1b1228, .94);
                    line(x+.05, .18*sign+size*.68, x, .18*sign, .017, GOLD, 1);
                }
            }
            pose.popPose();
        }
    }

    private void at(Vec3 pos) {
        pose.pushPose();
        pose.translate(pos.x-camera.x, pos.y-camera.y, pos.z-camera.z);
    }

    private void vertex(Matrix4f mat, double x, double y, double z, int c, double alpha) {
        out.addVertex(mat, (float)x, (float)y, (float)z)
                .setColor(c>>16&255, c>>8&255, c&255, (int)(255*min(1, max(0, alpha*fade))));
    }

    private void line(double x, double y, double u, double v, double width, int color, double alpha) {
        double d = width*.5 / max(.0001, hypot(u-x, v-y));
        double a = (v-y)*d, b = (x-u)*d;
        var m = pose.last().pose();
        vertex(m,x-a,y-b,0,color,alpha);
        vertex(m,x+a,y+b,0,color,alpha);
        vertex(m,u+a,v+b,0,color,alpha);
        vertex(m,u-a,v-b,0,color,alpha);
    }

    private void ring(double x, double y, double r, int n, double phase, double width, int color, double alpha) {
        for (int i = 0; i < n; i++) {
            double a = phase + i*TAU/n, b = phase + (i+1)*TAU/n;
            line(x+r*cos(a),y+r*sin(a),x+r*cos(b),y+r*sin(b),width,color,alpha);
        }
    }

    private void star(double x, double y, double r, int color, double alpha) {
        var mat = pose.last().pose();
        for (int i = 0; i < 12; i++) {
            double a = i*TAU/12, b = (i+1)*TAU/12;
            vertex(mat,x,y,0,color,alpha);
            vertex(mat,x+r*cos(a),y+r*sin(a),0,color,0);
            vertex(mat,x+r*cos(b),y+r*sin(b),0,color,0);
            vertex(mat,x,y,0,color,alpha);
        }
        line(x-r*.46,y,x+r*.46,y,.009,color,alpha);
        line(x,y-r*.8,x,y+r*.8,.009,color,alpha);
    }

    private void seal(double r, double t, int c, double a) {
        ring(0,0,r,80,0,.013,c,a);
        ring(0,0,r*.978,80,0,.006,PALE,a);
        ring(0,0,r*.85,80,0,.011,c,a);
        ring(0,0,r*.62,64,0,.009,c,a*.7);
        for (int j = 0; j < 2; j++) ring(0,0,r*.85,4,t*.012+j*PI/4,.012,c,a*.8);
        for (int i = 0; i < 64; i++) {
            double p = i*TAU/64-t*.008, x = r*cos(p), y = r*sin(p);
            line(x*.88,y*.88,x*(i%4==0?.96:.92),y*(i%4==0?.96:.92),.013,c,a);
            if (i%8==0) {
                ring(x*.85,y*.85,r*.065,4,p,.012,PALE,a);
                star(x*.85,y*.85,.13,c,a);
            }
        }
    }

    private void crown(CrownPackets.Visual view, double t) {
        double open = 1-pow(1-min(1,t/17),3);
        float scale = (float)(.25 + .75*open + .018*sin(t*.11));
        pose.scale(scale,scale,scale);
        float previous = fade;
        fade = previous * envelope(t, 0, 36);
        seal(1.18,t,GOLD,.72);
        ring(0,0,.63,64,0,.021,ICE,.6);
        ring(0,0,.59,64,0,.008,PALE,.7);
        for (int i=0;i<32;i++) {
            double a = TAU*i/32+t*.009;
            double len = i%4==0 ? 1.49 : i%2==0 ? 1.30 : 1.23;
            line(1.19*cos(a),1.19*sin(a),len*cos(a),len*sin(a),.011,GOLD,.73);
            if (i%4==0) star(len*cos(a),len*sin(a),.12,GOLD,.92);
        }
        for (int i=0;i<8;i++) {
            boolean main = view.prime()==i;
            double a = PI/2+(i-view.prime())*PI/4 + .13*sin(t*.026) + (1-open)*PI;
            int order = Math.floorMod(i - view.prime() - 1, 8);
            fade = previous * envelope(t, order * 1.5, 37 + order * 2);
            if (fade <= 0) continue;
            double r = (main ? 1.30 : 1.02) * (.8 + .2 * fade);
            int c = COLORS[i];
            boolean active = (view.live() & 1<<i)!=0;
            double light = active ? 1 : (view.mask() & 1<<i)!=0 ? .21 : .085;
            pose.pushPose();
            pose.translate(r*cos(a),r*sin(a),0);
            if (main) pose.scale(1.32f,1.32f,1);
            star(0,0,.36,c,light*.91);
            ring(0,0,.201,4,0,.018,c,light);
            ring(0,0,.173,4,0,.009,PALE,light*.95);
            ring(0,0,.139,20,0,.012,c,light);
            if (active) rune(i,.082,c);
            if (main) {
                for(int j=-1;j<=1;j++) {
                    line(j*.092,.13,j*.14,.31-abs(j)*.056,.015,GOLD,.95);
                    star(j*.14,.31-abs(j)*.056,.083,PALE,.98);
                }
            }
            pose.popPose();
        }
        fade = previous;
    }

    private static float envelope(double t, double start, double end) {
        double k = max(0, min(1, min((t - start) / 7, (end - t) / 12)));
        return (float)(k*k*(3-2*k));
    }

    private void rune(int i, double size, int color) {
        String grid = RUNES[i];
        for (int k=0;k<grid.length();k+=2) {
            int a=grid.charAt(k)-48,b=grid.charAt(k+1)-48;
            double x=(a%3-1)*size, y=(1-a/3)*size, u=(b%3-1)*size, v=(1-b/3)*size;
            line(x,y,u,v,.038,color,.6);
            line(x,y,u,v,.016,PALE,.97);
        }
    }

    private void billboard() { pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation()); }

    private void effect(Effect f, float dt) {
        var v = f.view;
        int i = v.kind(), c = i == 8 ? GOLD : COLORS[i];
        double t = f.age + dt, u = min(1,t/f.duration()), q = 1-pow(1-u,3);
        fade = i == 8 ? envelope(t, 0, f.duration()) : (float)min(1,(1-u)*3);
        if (i == 0 || i == 2) {
            for (int j=0;j<14;j++) {
                double a = max(0,min(1,t/8-j*.033));
                at(v.from().lerp(v.to(),a).add(0,sin(PI*a)*.78,0));
                billboard();
                star(0,0,.24-j*.013,c,1-j*.061);
                pose.popPose();
            }
            at(v.to());
            billboard();
            ring(0,0,q*.79,4,t*.1,.029,c,.96);
            ring(0,0,q*.71,4,-t*.1,.012,PALE,.88);
            star(0,0,1.2*(1-u),c,.93);
            rune(i,.22,c);
            pose.popPose();
            return;
        }
        at(v.to().add(0,.045,0));
        double radius = switch(i) {
            case 8 -> 2.95;
            case 7 -> v.from().distanceTo(v.to());
            case 1,5 -> v.prime()==i ? 3 : 1.92;
            default -> 1.42;
        };
        double spread = radius*(.09+.91*(1-pow(1-min(1,t/13),3)));
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(90));
        seal(spread,t*2,c,.91);
        ring(0,0,spread*.99,96,0,.14,c,.24);
        if (i==8) ring(0,0,spread*.41,64,t*.15,.045,ICE,.71);
        pose.popPose();
        int n = i==8 || i==7 ? 48 : 24;
        if (i == 7 || i == 8) {
            for (int j=0;j<72;j++) {
                double phase = TAU*j/72 + t*.022;
                double distance = spread*(.36+.66*abs(cos(j*3.1)));
                pose.pushPose();
                pose.translate(distance*cos(phase), (.3+2.2*abs(sin(j*7)))*q, distance*sin(phase));
                billboard();
                star(0,0,.07+.085*abs(sin(j)),j%3==0?PALE:c,.93);
                pose.popPose();
            }
        }
        for (int j=0;j<n;j++) {
            double a = j*TAU/n + t*(i==4?.19:i==6?.11:.021);
            double h = switch(i) {
                case 7 -> (1.5+.77*sin(13*j))*sin(PI*u);
                case 5 -> .35+.22*cos(j*5);
                case 1 -> .6+.28*sin(3*a+t*.17);
                case 3 -> 1.9*(j%5)/5;
                case 4,6 -> 1.8*(j%9)/9;
                default -> 2.9*pow(1-u,2)*(.65+.35*cos(7*j));
            };
            double r = spread*(.91+.09*cos(j*3));
            pose.pushPose();
            pose.translate(r*cos(a),0,r*sin(a));
            pose.mulPose(Axis.YP.rotation((float)(PI/2-a)));
            if (i==4 || i==6) {
                line(-.31,h-.11,.31,h+.11,.047,c,.95);
                line(-.21,h-.08,.22,h+.08,.016,PALE,.9);
            } else {
                line(0,0,0,h,.14,c,.14);
                line(0,0,0,h,.016,c,.82);
                if (i==7) {
                    for (int k=0;k<6;k++) {
                        double b = k/6., z = (k+1)/6.;
                        double drift = .32*sin(a*7+t*.35);
                        line(drift*b*b,b*h,drift*z*z,z*h,.24*(1-b),k<2?GOLD:c,.9-.1*k);
                        line(drift*b*b,b*h,drift*z*z,z*h,.48*(1-b),c,.32);
                    }
                }
                if (i==7 || i==5) {
                    line(-.14,0,0,h,.05,c,.67);
                    line(.14,0,0,h,.05,c,.67);
                }
                if (j%4==0) ring(0,h,.103,4,0,.019,PALE,.9);
            }
            pose.popPose();
            pose.pushPose();
            pose.translate(r*cos(a),h,r*sin(a));
            billboard();
            star(0,0,.16,c,.85);
            pose.popPose();
        }
        pose.popPose();
    }

    private void mirage(Mirage m, float dt) {
        at(m.getPosition(dt));
        pose.mulPose(Axis.YP.rotationDegrees(-Minecraft.getInstance().gameRenderer.getMainCamera().getYRot()));
        int c = COLORS[3];
        for (int j=0;j<36;j++) {
            double y=j*.05, r = j<15 ? .22 : j<28 ? .27 : .24;
            double x = .045*sin(j*.7+m.tickCount*.4);
            line(x-r,y,x+r,y,.047,c,.44);
            if (j<15) line(x,y,x,y+.05,.06,PALE,.6);
            if (j>=17 && j<27) line(-.39,y,.39,y,.028,c,.7);
        }
        line(-.15,1.55,.15,1.55,.028,PALE,1);
        star(0,1.56,.45,c,1);
        ring(0,1.05,.83,8,m.tickCount*.03,.013,c,.92);
        ring(0,1.05,.76,4,-m.tickCount*.04,.017,c,.92);
        pose.popPose();
    }

    private void flush() {
        // In first person the local crown may be the only active effect and emit no vertices.
        var mesh = out.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
    }
}
