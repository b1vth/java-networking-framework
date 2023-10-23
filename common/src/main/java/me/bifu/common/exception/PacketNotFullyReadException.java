package me.bifu.common.exception;

public class PacketNotFullyReadException extends Exception {

    public PacketNotFullyReadException(String errorMessage) {
        super(errorMessage);
    }
}
