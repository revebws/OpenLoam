package wtf.loam.mod.config.ui;

import kotlin.ranges.RangesKt;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL20;
import wtf.loam.mod.Loam;

/** Shader that draws rounded rectangles with a border, or their blurred shadow. */
final class ShapeShader {
    public static final ShapeShader INSTANCE = new ShapeShader();
    private static final int program = INSTANCE.createProgram();
    private static final int rectUniform = INSTANCE.getUniformLocation("u_rect");
    private static final int radiusUniform = INSTANCE.getUniformLocation("u_radius");
    private static final int fillUniform = INSTANCE.getUniformLocation("u_fill");
    private static final int borderUniform = INSTANCE.getUniformLocation("u_border");
    private static final int borderWidthUniform = INSTANCE.getUniformLocation("u_borderWidth");
    private static final int blurUniform = INSTANCE.getUniformLocation("u_blur");

    private ShapeShader() {
    }

    public final void drawShape(Rect bounds, float radius, int fill, int border, float borderWidth, float blur) {
        Rect quad = blur > 0.0F ? bounds.inset(-blur) : bounds;
        GlStateManager.disableTexture2D();
        if (program == 0) {
            GlStateManager.color((fill >> 16 & 0xFF) / 255.0F, (fill >> 8 & 0xFF) / 255.0F, (fill & 0xFF) / 255.0F, (fill >>> 24) / 255.0F);
            UiRenderer.getCompanion().drawQuad(quad.getX(), quad.getY(), quad.getRight(), quad.getBottom(), false);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableTexture2D();
        } else {
            GL20.glUseProgram(program);
            GL20.glUniform4f(rectUniform, bounds.getX(), bounds.getY(), bounds.getRight(), bounds.getBottom());
            GL20.glUniform1f(radiusUniform, RangesKt.coerceAtMost(radius, Math.min(bounds.getWidth(), bounds.getHeight()) / 2.0F));
            this.setColorUniform(fillUniform, fill);
            this.setColorUniform(borderUniform, border);
            GL20.glUniform1f(borderWidthUniform, borderWidth);
            GL20.glUniform1f(blurUniform, blur);
            UiRenderer.getCompanion().drawQuad(quad.getX(), quad.getY(), quad.getRight(), quad.getBottom(), false);
            GL20.glUseProgram(0);
            GlStateManager.enableTexture2D();
        }
    }

    private final void setColorUniform(int uniform, int color) {
        GL20.glUniform4f(
            uniform, (color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24) / 255.0F
        );
    }

    private final int getUniformLocation(String name) {
        return program == 0 ? -1 : GL20.glGetUniformLocation(program, name);
    }

    private final int createProgram() {
        int vertexShader = this.compileShader(
            GL20.GL_VERTEX_SHADER,
            "#version 120\n\nvarying vec2 v_position;\n\nvoid main() {\n    v_position = gl_Vertex.xy;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}"
        );
        int fragmentShader = this.compileShader(
            GL20.GL_FRAGMENT_SHADER,
            "#version 120\n\nuniform vec4 u_rect;\nuniform float u_radius;\nuniform vec4 u_fill;\nuniform vec4 u_border;\nuniform float u_borderWidth;\nuniform float u_blur;\n\nvarying vec2 v_position;\n\nvoid main() {\n    vec2 center = (u_rect.xy + u_rect.zw) * 0.5;\n    vec2 extent = (u_rect.zw - u_rect.xy) * 0.5;\n    vec2 q = abs(v_position - center) - extent + u_radius;\n    float d = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - u_radius;\n\n    if (u_blur > 0.0) {\n        gl_FragColor = vec4(u_fill.rgb, u_fill.a * (1.0 - smoothstep(-u_blur, u_blur, d)));\n        return;\n    }\n\n    float outer = clamp(0.5 - d, 0.0, 1.0);\n    float inner = clamp(0.5 - d - u_borderWidth, 0.0, 1.0);\n    vec4 color = mix(vec4(u_border.rgb * u_border.a, u_border.a), vec4(u_fill.rgb * u_fill.a, u_fill.a), inner) * outer;\n    gl_FragColor = color.a > 0.0 ? vec4(color.rgb / color.a, color.a) : vec4(0.0);\n}"
        );
        if (vertexShader != 0 && fragmentShader != 0) {
            int linkedProgram = GL20.glCreateProgram();
            GL20.glAttachShader(linkedProgram, vertexShader);
            GL20.glAttachShader(linkedProgram, fragmentShader);
            GL20.glLinkProgram(linkedProgram);
            GL20.glDeleteShader(vertexShader);
            GL20.glDeleteShader(fragmentShader);
            if (GL20.glGetProgrami(linkedProgram, GL20.GL_LINK_STATUS) == 0) {
                Loam.getLogger().error("Config shape shader failed to link: " + GL20.glGetProgramInfoLog(linkedProgram, 1024));
                GL20.glDeleteProgram(linkedProgram);
                return 0;
            } else {
                return linkedProgram;
            }
        } else {
            return 0;
        }
    }

    private final int compileShader(int shaderType, String source) {
        int shader = GL20.glCreateShader(shaderType);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0) {
            Loam.getLogger().error("Config shape shader failed to compile: " + GL20.glGetShaderInfoLog(shader, 1024));
            GL20.glDeleteShader(shader);
            return 0;
        } else {
            return shader;
        }
    }
}
