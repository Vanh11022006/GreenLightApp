//package com.app.greenlight.utils.dowloadFile;
//
//import android.net.Uri;
//import android.os.Environment;
//import android.util.Log;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//
//import com.liulishuo.okdownload.DownloadTask;
//import com.liulishuo.okdownload.SpeedCalculator;
//import com.liulishuo.okdownload.StatusUtil;
//import com.liulishuo.okdownload.core.breakpoint.BreakpointInfo;
//import com.liulishuo.okdownload.core.cause.EndCause;
//import com.liulishuo.okdownload.core.cause.ResumeFailedCause;
//import com.liulishuo.okdownload.core.listener.DownloadListener2;
//
//import java.io.File;
//import java.util.Objects;
//import java.util.concurrent.atomic.AtomicLong;
//
//public class DownloadFile extends DownloadListener2 {
//
//    private final AtomicLong progress = new AtomicLong();
//    private SpeedCalculator speedCalculator;
//    private ICallBackDowloadFile callBackDowloadFile;
//    private String url = "";
//    private int countError;
//    private String parth = "";
//    private String pathname = "storage/emulated/0/";
//
//    public DownloadFile(String url, ICallBackDowloadFile callBackDowloadFile) {
//        this.url = url;
//        this.callBackDowloadFile = callBackDowloadFile;
//
//        /** Bắt đầu tải file về máy */
//        startDownload();
//    }
//
//    private void startDownload() {
//        Uri uri = folderFile();
//        DownloadTask task = new DownloadTask.Builder(url, uri)
//                .setMinIntervalMillisCallbackProcess(300)
//                .setPassIfAlreadyCompleted(false)
//                .build();
//        task.enqueue(this);
//    }
//
//    public Uri folderFile() {
//        boolean is_creat = false;
//        File file = new File(pathname); //Creates app specific folder
//        if (!file.exists())
//            is_creat = file.mkdir();
//        Log.e("folderFile", " " + is_creat);
//        return Uri.fromFile(file);
//    }
//
//    @Override
//    public void taskStart(@NonNull DownloadTask task) {
//        speedCalculator = new SpeedCalculator();
////        Log.e("taskStart", " ");
//    }
//
//    @Override
//    public void downloadFromBeginning(@NonNull DownloadTask task, @NonNull BreakpointInfo info, @NonNull ResumeFailedCause cause) {
//        super.downloadFromBeginning(task, info, cause);
//        progress.set(0);
////        Log.e("downloadFromBeginning", " ");
//    }
//
//    @Override
//    public void downloadFromBreakpoint(@NonNull DownloadTask task, @NonNull BreakpointInfo info) {
//        super.downloadFromBreakpoint(task, info);
//        progress.set(info.getTotalOffset());
////        Log.e("downloadFromBreakpoint", " ");
//    }
//
//    @Override
//    public void fetchProgress(@NonNull DownloadTask task, int blockIndex, long increaseBytes) {
//        super.fetchProgress(task, blockIndex, increaseBytes);
//        speedCalculator.downloading(increaseBytes);
//        final String status = "progress " + speedCalculator.speed();
//        final long offset = progress.addAndGet(increaseBytes);
//        String progerssMax = StatusUtil.getStatus(task).toString();
//        BreakpointInfo breakpointInfo = com.liulishuo.okdownload.StatusUtil.getCurrentInfo(task);
//        if (breakpointInfo != null) {
//            final float percent = (float) breakpointInfo.getTotalOffset() / breakpointInfo.getTotalLength();
////            Log.e("percent", " " + breakpointInfo.getTotalOffset() + " " + breakpointInfo.getTotalLength());
//            callBackDowloadFile.onProcessing(breakpointInfo.getTotalOffset(), breakpointInfo.getTotalLength());
//        }
//
////        StatusUtil.Status status1 = StatusUtil.
////                Log.e("progerssMax", "" + progerssMax);
////        callBackDowloadFile.onProcessing(task);
//        Log.d("DownloadFile", "" + status);
//    }
//
//    @Override
//    public void taskEnd(@NonNull DownloadTask task, @NonNull EndCause cause, @Nullable Exception realCause) {
//
////        if (realCause != null && TextUtils.isEmpty(parth)) {
//////            callBackDowloadFile.onFailed();
////            Log.e("DownloadFile", "taskEnd with realCause", realCause);
////            countError++;
////            if (countError >= 5) {
////                Log.d("DownloadFile", "error");
////                callBackDowloadFile.onFailed();
////            } else
////                startDownload(url);
////
////        } else {
//
//        try {
//            parth = Objects.requireNonNull(task.getFile()).getPath();
//            File file = new File(parth);
//            Log.e("taskEnd", " " + file.exists() + " " + parth);
//
//            if (file.exists()) {
//                callBackDowloadFile.onSuccess(parth);
//            } else {
//                countError++;
//                Log.d("DownloadFile", "reload");
//                if (countError >= 10) {
//                    Log.d("DownloadFile", "error " + realCause.getMessage());
//                    callBackDowloadFile.onFailed();
//                } else
//                    startDownload();
//            }
//        } catch (Exception e) {
//            callBackDowloadFile.onFailed();
//            Log.e("taskEnd Exception", " " + e.getMessage());
//        }
////        }
//    }
//}
