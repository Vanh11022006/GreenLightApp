package com.greenlightvietnam.greenlight.utils.dowloadFile;


public interface ICallBackDowloadFile {
    void onProcessing(long totalOffset, long totalLength);

    void onSuccess(String uriPath);

    void onFailed();
}
