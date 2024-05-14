package pl.wfa.common.logger;


import org.apache.logging.log4j.Logger;

public class LogManager {

    public static Logger getLogger() {
        return org.apache.logging.log4j.LogManager.getLogger();
    }
}
