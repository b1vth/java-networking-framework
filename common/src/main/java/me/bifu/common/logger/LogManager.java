package me.bifu.common.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogManager {

    public static Logger getLogger() {
        return LoggerFactory.getLogger(org.slf4j.helpers.Util.getCallingClass());
    }
}
