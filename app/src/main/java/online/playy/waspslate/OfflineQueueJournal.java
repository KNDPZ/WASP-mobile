package online.playy.waspslate;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Atomic private checkpoint for queued download metadata, never audio bytes. */
final class OfflineQueueJournal {
    private static final int MAX_BYTES=32*1024*1024;
    static String read(File file)throws IOException {
        if(file==null||!file.isFile())return null;
        if(file.length()>MAX_BYTES)throw new IOException("Download checkpoint too large");
        try(FileInputStream in=new FileInputStream(file);
            ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[8192];int n;
            while((n=in.read(buffer))!=-1){
                if(out.size()+n>MAX_BYTES)throw new IOException("Download checkpoint too large");
                out.write(buffer,0,n);
            }
            return new String(out.toByteArray(),StandardCharsets.UTF_8);
        }
    }
    static void write(File file,String state)throws IOException {
        if(file==null)return;
        File dir=file.getParentFile();
        if(dir==null||(!dir.isDirectory()&&!dir.mkdirs()))throw new IOException("Cannot create queue directory");
        byte[] bytes=state.getBytes(StandardCharsets.UTF_8);
        if(bytes.length>MAX_BYTES)throw new IOException("Download checkpoint too large");
        File temp=new File(dir,file.getName()+".tmp");
        try(FileOutputStream out=new FileOutputStream(temp)){
            out.write(bytes);out.flush();out.getFD().sync();
        }
        // Replacing the checkpoint is atomic on the device filesystem. On
        // unusual providers that do not expose ATOMIC_MOVE, fallback retains
        // a complete new file without truncating the existing checkpoint.
        try{
            Files.move(temp.toPath(),file.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }catch(java.nio.file.AtomicMoveNotSupportedException ignored){
            Files.move(temp.toPath(),file.toPath(),StandardCopyOption.REPLACE_EXISTING);
        }
    }
    private OfflineQueueJournal(){}
}
