package remotedvr.swiftconnection.dvr;


import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

import io.reactivex.disposables.Disposable;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;


public class ADPCMAudioEncoder {
	public static final String TAG = "__ADPCMAudioEncoder__";

	Disposable mDisposable;
    AudioRecord  mRecorder;

    Peer mPeer;

    Handler mSendTwoWayAudioHandler = null;
    Runnable mRunnableToSendTwoWayAudio;

    boolean mSendingRun = false;


    int 	 	m_nSize = -1;
    int 	 	m_nRate = -1;
    int         m_audio_format;

    byte[]		mBuffer = null;

    public ADPCMAudioEncoder() {
        HandlerThread handlerSendThread = new HandlerThread("SendADPCMAudioEncoder");
        handlerSendThread.start();
        mSendTwoWayAudioHandler = new Handler(handlerSendThread.getLooper());

        mRunnableToSendTwoWayAudio = new Runnable() {
            @Override
            public void run() {
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_URGENT_AUDIO);
                    // avoid AudioRecord initialization error on the very first RECORD_AUDIO
                    // permission granted
                    Thread.sleep(500);

                    if (mRecorder == null) {
                        try {
                            mRecorder = new AudioRecord(MediaRecorder.AudioSource.MIC,
                                    m_nRate,
                                    AudioFormat.CHANNEL_IN_MONO,
                                    m_audio_format,
                                    m_nSize);
                        } catch(Exception e) {
                            Log.e(TAG, "error on audio");
                            e.printStackTrace();
                        }
                        return;
                    }

                    mRecorder.startRecording();
                    _start();

                    while (mSendingRun) {
                        int readSize = mRecorder.read(mBuffer, 0, mBuffer.length);
                        if (readSize <= 0)
                            continue;

//                        Log.e(TAG, "\nbuffer = " + Arrays.toString(buffer));

                        int nADPCMBufLength = 640;
                        int nTwoWayBufLength = 164;
                        for (int count = 0; count * nADPCMBufLength < m_nSize; ++count) {
                            short[] sADPCMBuf = new short[nADPCMBufLength];
                            short[] sADPCMBufTemp = new short[nADPCMBufLength / 2];
                            byte[] bADPCMBuf = new byte[nADPCMBufLength];
                            byte[] bTwoWayOutput = new byte[nTwoWayBufLength];
                            System.arraycopy(mBuffer, count * nADPCMBufLength, bADPCMBuf, 0, nADPCMBufLength);

                            // to turn bytes to shorts as either big endian or little endian.
                            ByteBuffer.wrap(bADPCMBuf).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(sADPCMBufTemp);

                            System.arraycopy(sADPCMBufTemp, 0, sADPCMBuf, 0, nADPCMBufLength / 2);

                            mPeer.ADPCMEncoderProcess(sADPCMBuf, nADPCMBufLength, bTwoWayOutput, nTwoWayBufLength);
                            mPeer.twowaySendbuffer(bTwoWayOutput, nTwoWayBufLength);
                            Log.e(TAG, "audio recorder is sending");
                            Log.e(TAG, "\n" + Arrays.toString(bTwoWayOutput));
                        }
                    }
                    Log.d(TAG, "audio recorder is stopping....");

                } catch (Exception e) {
//                    RecorderRelease();
//                    mSendTwoWayAudioHandler.removeCallbacks(mRunnableToSendTwoWayAudio);
                    e.printStackTrace();
                    Log.e(TAG, "Audio Error");
                }
            }
        };
    }

    private synchronized void init(Peer peer) {
        this.mPeer = peer;
        mPeer.ADPCMEncoderInit(1, 16, m_nRate);

        if (mRecorder != null)
            release();

        if (mBuffer == null) {
            CheckValidSampleRates();
        	mBuffer = new byte[m_nSize];
        }

        try {
//	        mRecorder = new AudioRecord(MediaRecorder.AudioSource.MIC,
//	        		m_nRate,
//	                AudioFormat.CHANNEL_IN_MONO,
//	                AudioFormat.ENCODING_PCM_16BIT,
//	                m_nSize);

            mRecorder = new AudioRecord(MediaRecorder.AudioSource.MIC,
                    m_nRate,
                    android.media.AudioFormat.CHANNEL_IN_MONO,
                    m_audio_format,
                    m_nSize);

        } catch(Exception e){

        	Log.e(TAG, "error on audio");
        	e.printStackTrace();
        }

    }

    public void start(final Peer peer) {
        this.init(peer);
        this.mSendTwoWayAudioHandler.removeCallbacks(this.mRunnableToSendTwoWayAudio);
        this.mSendTwoWayAudioHandler.post(this.mRunnableToSendTwoWayAudio);
    }

//    public void start(final Peer peer) {
//        mThread = new Thread() {
//
//            @Override
//            public void run() {
//                peer.ADPCMEncoderInit(1, 16, m_nRate);
//
//                try {
//
//
//                    // avoid AudioRecord initialization error on the very first RECORD_AUDIO
//                    // permission granted
//                    Thread.sleep(500);
//
//                    mRecorder.startRecording();
//                    _start();
//
//                    Log.d(TAG, "audio recorder is starting....");
//
//                    while (mSendingRun) {
//                        int readSize = mRecorder.read(mBuffer, 0, mBuffer.length);
//                        if (readSize <= 0)
//                            continue;
//
//                        int nADPCMBufLength = 640;
//                        int nTwoWayBufLength = 164;
//                        for (int count = 0; count * nADPCMBufLength < m_nSize; ++count) {
//                            short[] sADPCMBuf = new short[nADPCMBufLength];
//                            short[] sADPCMBufTemp = new short[nADPCMBufLength / 2];
//                            byte[] bADPCMBuf = new byte[nADPCMBufLength];
//                            byte[] bTwoWayOutput = new byte[nTwoWayBufLength];
//                            System.arraycopy(mBuffer, count * nADPCMBufLength, bADPCMBuf, 0, nADPCMBufLength);
//
//                            // to turn bytes to shorts as either big endian or little endian.
//                            ByteBuffer.wrap(bADPCMBuf).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(sADPCMBufTemp);
//
//                            System.arraycopy(sADPCMBufTemp, 0, sADPCMBuf, 0, nADPCMBufLength / 2);
//
//                            peer.ADPCMEncoderProcess(sADPCMBuf, nADPCMBufLength, bTwoWayOutput, nTwoWayBufLength);
//                            peer.twowaySendbuffer(bTwoWayOutput, nTwoWayBufLength);
//                            Log.e(TAG, "audio recorder is sending");
//                        }
//                    }
//                    Log.d(TAG, "audio recorder is stopping....");
//
//
//                } catch (Exception e) {
//                    release();
//
//                    e.printStackTrace();
//                    Log.e(TAG, "Audio Error");
//                }
//
//            }
//        };
//        mThread.start();
//    }
    
    public void stop() {
        _stop();
        this.mSendTwoWayAudioHandler.removeCallbacks(this.mRunnableToSendTwoWayAudio);
        release();
    }

    synchronized private void release() {
        Log.d(TAG, "[release]");
        if (mRecorder != null) {
            if (mRecorder.getState() == AudioRecord.STATE_INITIALIZED
                    && mRecorder.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING)
                mRecorder.stop();

            mRecorder.release();
            mRecorder = null;
        }

        Log.d(TAG, "[release] done");
    }

    private void _start() {
        synchronized (this) {
            mSendingRun = true;
        }
    }

    private void _stop() {
        synchronized (this) {
            mSendingRun = false;
        }
    }


    public void CheckValidSampleRates() {
        
        for (int rate : new int[] {8000, 11025, 16000, 22050, 44100, 48000}) {  // add the rates you wish to check against
        	//get min buf size
            int minBufferSize = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            m_audio_format = AudioFormat.ENCODING_PCM_16BIT;

            // not support 16 bit
            if(minBufferSize == AudioRecord.ERROR_BAD_VALUE){
            	minBufferSize = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_8BIT);
                m_audio_format = AudioFormat.ENCODING_PCM_8BIT;
            }

            //valid rate
            if(minBufferSize > 0){
                Log.i(TAG, "valid sampleRate= " + rate + " min buffer size= " + minBufferSize);
                
                //adaptively change to the supported rate
            	m_nRate = rate;
            	int nMinAcceptableSize = 1280;

            	//if device only supported high rate, than buffer size need also higher(bigger)
            	while(minBufferSize > nMinAcceptableSize){
            		nMinAcceptableSize *= 2;
            	}
            	m_nSize = nMinAcceptableSize;
            	break;
            }
        }

        // not support any size
        if(m_nSize == AudioRecord.ERROR){
            Log.e(TAG, "ERROR on AUDIO rate, set to default");
        	m_nSize = 1280;
        	m_nRate = 8000;
        }
    }
}