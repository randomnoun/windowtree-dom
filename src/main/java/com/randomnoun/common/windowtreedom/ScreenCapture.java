package com.randomnoun.common.windowtreedom;

/* (c) 2013 randomnoun. All Rights Reserved. This work is licensed under a
 * BSD Simplified License. (http://www.randomnoun.com/bsd-simplified.html)
 */

import java.awt.AWTException; 
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import javax.imageio.ImageIO;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.apache.log4j.Logger;
import org.apache.xpath.XPathAPI;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

// import com.randomnoun.common.log4j2.Log4j2CliConfiguration;
import com.sun.jna.Memory;
import com.randomnoun.common.jna.GDI32;
//import com.sun.jna.platform.win32.GDI32;
//import com.sun.jna.platform.win32.GDI32.BITMAPINFO;
//import com.sun.jna.platform.win32.GDI32.RECT;
import com.sun.jna.platform.win32.Kernel32;
import com.randomnoun.common.jna.User32;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinDef.HBITMAP;
import com.sun.jna.platform.win32.WinDef.HDC;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.RECT;
import com.sun.jna.platform.win32.WinGDI.BITMAPINFO;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.platform.win32.WinUser.WINDOWINFO;
//import com.sun.jna.platform.win32.User32.WINDOWINFO;
//import com.sun.jna.platform.win32.W32API;
//import com.sun.jna.platform.win32.W32API.HANDLE;
//import com.sun.jna.platform.win32.W32API.HBITMAP;
//import com.sun.jna.platform.win32.W32API.HDC;
//import com.sun.jna.platform.win32.W32API.HWND;
//import com.sun.jna.platform.win32.W32API.DWORD;
import com.sun.jna.platform.win32.WinGDI;


/** This program grabs a window that matches a WindowTreeDOM XPath,
 * and saves an image of it to a directory. If the target.png file already exists,
 * then the files target-1.png, target-2.png (etc) are created.
 * 
 * Window XPaths look something like:
 * <pre>
 * ".//window[@title='Microsoft Access']//window[@class='OSysRel' and @title='Relationships' ]/window[@class='ODsk']"
 * </pre>
 * 
 * 
 * @author knoxg
 */
public class ScreenCapture {
    
    


	/** Logger instance for this class */
	Logger logger = Logger.getLogger(ScreenCapture.class);
	
	final static User32 lib = User32.INSTANCE;
	final static Kernel32 klib = Kernel32.INSTANCE;

	/** Filename of image file to create  */
	private String outputImageFilename = null;
	
	/** XPath to window to capture */
	private String windowXPath = null;
	
	/**  Returns the outputImageFilename
	 * @return the outputImageFilename
	 */
	public String getOutputImageFilename() {
		return outputImageFilename;
	}

	/** Sets the outputImageFilename
	 * @param outputImageFilename the outputImageFilename to set
	 */
	public void setOutputImageFilename(String outputImageFilename) {
		this.outputImageFilename = outputImageFilename;
	}
	
	public void setWindowXPath(String windowXPath) {
		this.windowXPath = windowXPath;
	}

	// from http://stackoverflow.com/questions/4433994/java-window-image
	public BufferedImage capture(HWND hWnd) {

        HDC hdcWindow = User32.INSTANCE.GetDC(hWnd);
        HDC hdcMemDC = GDI32.INSTANCE.CreateCompatibleDC(hdcWindow);

        RECT bounds = new RECT();
        User32.INSTANCE.GetClientRect(hWnd, bounds);

        int width = bounds.right - bounds.left;
        int height = bounds.bottom - bounds.top;

        HBITMAP hBitmap = GDI32.INSTANCE.CreateCompatibleBitmap(hdcWindow, width, height);

        HANDLE hOld = GDI32.INSTANCE.SelectObject(hdcMemDC, hBitmap);
        DWORD SRCCOPY = new DWORD(0x00CC0020);
        GDI32.INSTANCE.BitBlt(hdcMemDC, 0, 0, width, height, hdcWindow, 0, 0, SRCCOPY);

        GDI32.INSTANCE.SelectObject(hdcMemDC, hOld);
        GDI32.INSTANCE.DeleteDC(hdcMemDC);

        BITMAPINFO bmi = new BITMAPINFO();
        bmi.bmiHeader.biWidth = width;
        bmi.bmiHeader.biHeight = -height;
        bmi.bmiHeader.biPlanes = 1;
        bmi.bmiHeader.biBitCount = 32;
        bmi.bmiHeader.biCompression = WinGDI.BI_RGB;

        Memory buffer = new Memory(width * height * 4);
        GDI32.INSTANCE.GetDIBits(hdcWindow, hBitmap, 0, height, buffer, bmi, WinGDI.DIB_RGB_COLORS);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, width, height, buffer.getIntArray(0, width * height), 0, width);

        GDI32.INSTANCE.DeleteObject(hBitmap);
        User32.INSTANCE.ReleaseDC(hWnd, hdcWindow);

        return image;

    }

	
	
	/** Something 
	 * @throws TransformerException 
	 * @throws ParserConfigurationException 
	 * @throws IOException */
	public void savePngImage() throws ParserConfigurationException, TransformerException, IOException {
        WindowTreeDom wtd = new WindowTreeDom();
		Document windows = wtd.getDom();

		NodeList relWindows = XPathAPI.selectNodeList(windows, windowXPath);
		if (relWindows.getLength()>1) {
			throw new IllegalStateException("Found more than 1 matching window");
		} else if (relWindows.getLength()==0) {
			throw new IllegalStateException("Found no matching window");
		}
		Element relWindowEl = (Element) relWindows.item(0);
		WINDOWINFO relWi = new WINDOWINFO();
		lib.GetWindowInfo(wtd.getHwnd(relWindowEl), relWi);
		lib.SetForegroundWindow(wtd.getHwnd(relWindowEl));
		
		// wait for window to refresh
		try { Thread.sleep(500); } catch (InterruptedException ie) { }
		File outputFile = new File(outputImageFilename);
		String newFilename = null;
		int i=1;
		while (outputFile.exists()) {
			int pos = outputImageFilename.indexOf("."); 
			if (pos!=-1) {
				newFilename = outputImageFilename.substring(0, pos) + "-" + i + 
				  outputImageFilename.substring(pos);
			} else {
				newFilename = outputImageFilename = "-" + i;
			}
			outputFile = new File(newFilename);
			i++;
		}
		BufferedImage bi = capture(wtd.getHwnd(relWindowEl));
		ImageIO.write(bi, "PNG", outputFile);
		logger.info("Created " + outputFile.getCanonicalPath());
		
	}
	
	/** Returns the usage information which will be sent to stdout if invalid
	 * command-line arguments are supplied.
	 * @throws IOException 
	 */
	public static String usage() throws IOException {
		Properties buildProperties = getBuildProperties();
		String mavenRelease = "(local build)";
		if (buildProperties!=null) {
			mavenRelease = buildProperties.getProperty("maven.pom.version");
			if (mavenRelease.equals("${pom.version}")) { mavenRelease="(local build)"; }
		}
		return
		  "ScreenCapture " + mavenRelease + "\n" +
		  "Usage: \n" +
		  "  java " + ScreenCapture.class.getName() + " [options]\n" +
		  "where [options] are:\n" +
		  " -h -?     displays this helptext\n" +
		  " -o file   output image\n" +
		  " -x path   xpath to window\n";
	}

	
	/** Command-line interface.
	 * 
	 * <p>See the class javadocs for more information
	 *
	 * @param args command-line arguments
	 */
	public static void main(String args[]) throws ParserConfigurationException, TransformerException, IOException, AWTException {
		ScreenCapture sc = new ScreenCapture();
		try {
			Properties log4jProps = null;
			try {
				log4jProps = new Properties();
				log4jProps.load(new FileInputStream(new File("log4j.properties")));
			} catch (Exception e) {
				log4jProps = null;
			}
			
			//Log4j2CliConfiguration lcc = new Log4j2CliConfiguration();
			//lcc.init("[ScreenCapture] ", log4jProps);
			int argIndex = 0;
	
			if (args.length < 1) { 
				System.out.println(usage());
				throw new IllegalArgumentException("Expected target image and xpath filename");
			}
			while (argIndex < args.length && args[argIndex].startsWith("-")) {
				if (args[argIndex].startsWith("-o")) {
					sc.setOutputImageFilename(args[argIndex+1]);
					argIndex += 2;
				} else if (args[argIndex].equals("-x")) {
					sc.setWindowXPath(args[argIndex+1]);
				    argIndex += 2;
				} else {
					System.out.println(usage());
					throw new IllegalArgumentException("Unknown switch '" + args[argIndex] + "' supplied");
				}
			}
			
			sc.logger.debug("log4j.properties " + (log4jProps == null ? "not loaded; using defaults" : "loaded" ));
			
			//msarc.setOutputImageFilename("C:\\msaccess.png");
			//msarc.setOutputHtmlFilename("C:\\msaccess.html");
			sc.savePngImage();
			
		} catch (Exception e) {
			sc.logger.error("Exception in main", e);
			System.exit(1);
		}
		
		System.exit(0);
		
	}
	
	public static Properties getBuildProperties() throws IOException {
		InputStream is = ScreenCapture.class.getClassLoader().getResourceAsStream("build.properties");
    	Properties props = new Properties();
    	if (is==null) {
    		return null;
    	} else {
	    	props.load(is);
	    	is.close();
    	}
    	return props;
	}

	
	
}

