import java.io.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.*;
import com.android.apksig.*;
public class Sign{
 public static void main(String[] args)throws Exception{
 char[] pw=new String(java.nio.file.Files.readAllBytes(new File("build/pass").toPath())).trim().toCharArray();
 KeyStore ks=KeyStore.getInstance("PKCS12");ks.load(new FileInputStream("build/key.p12"),pw);
 ApkSigner.SignerConfig config=new ApkSigner.SignerConfig.Builder("DPI",(PrivateKey)ks.getKey("dpi",pw),Collections.singletonList((X509Certificate)ks.getCertificate("dpi"))).build();
 File out=new File("pkg/app/Dpi.apk");
 new ApkSigner.Builder(Collections.singletonList(config)).setInputApk(new File("unsigned.apk")).setOutputApk(out).setV1SigningEnabled(true).setV2SigningEnabled(true).setV3SigningEnabled(false).setV4SigningEnabled(false).build().sign();
 ApkVerifier.Result v=new ApkVerifier.Builder(out).build().verify();
 System.out.println(v.getErrors()+" V1="+v.isVerifiedUsingV1Scheme()+" V2="+v.isVerifiedUsingV2Scheme());if(!v.isVerifiedUsingV1Scheme()||!v.isVerified())throw new Exception();
 }}
