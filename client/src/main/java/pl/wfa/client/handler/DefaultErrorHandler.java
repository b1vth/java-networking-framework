package pl.wfa.client.handler;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.util.StackTraceUtil;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DefaultErrorHandler extends ChannelDuplexHandler implements CloneableHandler {

    private final File file = Paths.get("", "error.txt").toFile();

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        LogManager.getLogger().error(cause);
        if(!file.exists()) file.createNewFile();

        final FileOutputStream fos = new FileOutputStream(file);
        final DataOutputStream outStream = new DataOutputStream(new BufferedOutputStream(fos));
        outStream.writeUTF(StackTraceUtil.stackTraceToString(cause));
        outStream.close();
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }


    @Override
    public CloneableHandler copy() {
        return new DefaultErrorHandler();
    }
}
