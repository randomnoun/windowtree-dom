package com.randomnoun.common.windowtreedom;

/* (c) 2013 randomnoun. All Rights Reserved. This work is licensed under a
 * BSD Simplified License. (http://www.randomnoun.com/bsd-simplified.html)
 */

import java.awt.AWTException; 
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.apache.log4j.Logger;
import org.apache.xpath.XPathAPI;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.randomnoun.common.XmlUtil;
import com.randomnoun.common.log4j2.Log4j2CliConfiguration;
import com.sun.jna.Memory;
import com.randomnoun.common.jna.GDI32;
//import com.sun.jna.platform.win32.GDI32;
//import com.sun.jna.platform.win32.GDI32.BITMAPINFO;
//import com.sun.jna.platform.win32.GDI32.RECT;
import com.sun.jna.platform.win32.Kernel32;
// import com.sun.jna.platform.win32.User32;
import com.randomnoun.common.jna.User32;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinDef.HBITMAP;
import com.sun.jna.platform.win32.WinDef.HDC;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.RECT;
import com.sun.jna.platform.win32.WinDef.WPARAM;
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


/** This program grabs the co-ordinates of the relationship windows in the
 * first access window it comes across, and creates two files:
 * 
 * 1) an image of the relationship diagram
 * 2) a file which can be used to create a HTML map
 * 
 * If I get really fancy later on then maybe it'd create SVG or something, but
 * that probably requires access to information that isn't contained in the
 * windows window tree.
 * 
 * @TODO handle maximimised relationship MDI window
 *
 * @author knoxg
 */
public class MSAccessRelationshipCapture {

	/** Logger instance for this class */
	Logger logger = Logger.getLogger(MSAccessRelationshipCapture.class);
	
	final static User32 lib = User32.INSTANCE;
	final static Kernel32 klib = Kernel32.INSTANCE;

	/** Filename of image file to create  */
	private String outputImageFilename = null;
	
	/** Filename of the file that will contain the HTML image map */
	private String outputHtmlFilename = null;
	
	/** Scale percentage */
	private long scale = 100;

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

	/**  Returns the outputHtmlFilename
	 * @return the outputHtmlFilename
	 */
	public String getOutputHtmlFilename() {
		return outputHtmlFilename;
	}

	/** Sets the outputHtmlFilename
	 * @param outputHtmlFilename the outputHtmlFilename to set
	 */
	public void setOutputHtmlFilename(String outputHtmlFilename) {
		this.outputHtmlFilename = outputHtmlFilename;
	}

	/** Sets the scale
	 * @param scale the scale to set
	 */
	public void setScale(long scale) {
		this.scale = scale;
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

        if (width * height * 4 == 0) {
        	throw new IllegalStateException("Size of capture window is 0 pixels. Try restoring it if it's minimised");
        }
        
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
	public void getRelationshipHtml() throws ParserConfigurationException, TransformerException, IOException {
        WindowTreeDom wtd = new WindowTreeDom();
		Document windows = wtd.getDom();

		// @TODO this croaks if the relationship MDI window is maximised
		NodeList relWindows = XPathAPI.selectNodeList(windows, 
		  ".//window[@title='Microsoft Access']//window[@class='OSysRel' and @title='Relationships' ]/window[@class='ODsk']");
		if (relWindows.getLength()>1) {
			throw new IllegalStateException("Found more than 1 MS Access Relationship window");
		} else if (relWindows.getLength()==0) {
			throw new IllegalStateException("Found no MS Access Relationship windows");
		}
		Element relWindowEl = (Element) relWindows.item(0);
		WINDOWINFO relWi = new WINDOWINFO();
		lib.GetWindowInfo(wtd.getHwnd(relWindowEl), relWi);
		lib.SetForegroundWindow(wtd.getHwnd(relWindowEl));

		PrintWriter pw = new PrintWriter(new File(outputHtmlFilename));
		pw.println("<map name=\"relMap\">");
		
		System.out.println(XmlUtil.getXmlString(relWindows.item(0), false));
		for (int i=0; i<relWindowEl.getChildNodes().getLength(); i++) {
			Element tableContainerEl = (Element) relWindowEl.getChildNodes().item(i);
			HWND hwnd = wtd.getHwnd(tableContainerEl);
			WINDOWINFO wi = new WINDOWINFO();
			lib.GetWindowInfo(hwnd, wi);

			// winspy++ 2005 can retrieve these window captions, but winspy++ 6.0 can't.
			// not having a huge amount of luck with JNA here
			/*
			char[] output = new char[100];
			int copied = lib.GetWindowText(hwnd, output, 100);
			String textMsgResponse = Native.toString(output);
			System.out.println("  " + tableContainerEl.getAttribute("hwnd") + " " + tableContainerEl.getAttribute("class") + " " + wi.rcWindow.left + "," + wi.rcWindow.top + "-" + wi.rcWindow.right + "," + wi.rcWindow.bottom + ", " + textMsgResponse + " (" + copied + " copied)");
			*/
			
			// SendMessageA works here, PostMesage doesn't
			// GetWindowText() doesn't either
			// SendMessage gives GPFs
			
			/* this works:
			Memory buffer = new Memory(200);
			buffer.setMemory(0, 200, (byte) 0);
			int copied = lib.SendMessageA(hwnd, User32.WM_GETTEXT, new W32API.WPARAM(100), buffer);
			String textMsgResponse = buffer.getString(0, false);
			System.out.println("  " + tableContainerEl.getAttribute("hwnd") + " " + tableContainerEl.getAttribute("class") + " " + wi.rcWindow.left + "," + wi.rcWindow.top + "-" + wi.rcWindow.right + "," + wi.rcWindow.bottom + ", " + textMsgResponse + " (" + copied + " copied)");
			*/
			
			// if Spy++ is running when this runs, then it causes a GPF
			// (probably due to both processes attempting to read the message response ?)
			Memory buffer = new Memory(200);
			buffer.setMemory(0, 200, (byte) 0);
			int copied = lib.SendMessage(hwnd, User32.WM_GETTEXT, new WPARAM(100), buffer);
			String tableWindowTitle = buffer.getString(0); // , true
			System.out.println("  " + tableContainerEl.getAttribute("hwnd") + " " + tableContainerEl.getAttribute("class") + " " + wi.rcWindow.left + "," + wi.rcWindow.top + "-" + wi.rcWindow.right + "," + wi.rcWindow.bottom + ", " + tableWindowTitle + " (" + copied + " copied)");
			// access displays multiple relationships between two tables by
			// repeating one of the tables on the diagram; e.g. "tablename_1"
			Pattern multipleTablePattern = Pattern.compile("^(.*)_[0-9]+$");
			Matcher m = multipleTablePattern.matcher(tableWindowTitle);
			if (m.matches()) {
				tableWindowTitle = m.group(1);
			}
			
			pw.println("<area href=\"#tableRef_" + tableWindowTitle + "\" alt=\"" + tableWindowTitle + "\" shape=\"rect\" coords=\"" +
				((wi.rcWindow.left-relWi.rcWindow.left) * scale / 100) + "," + 
				((wi.rcWindow.top-relWi.rcWindow.top) * scale / 100) + "," +
				((wi.rcWindow.right-relWi.rcWindow.left) * scale / 100) + "," + 
				((wi.rcWindow.bottom-relWi.rcWindow.top) * scale / 100) + 
				"\">");
		}
		pw.println("</map>");
		pw.close();
		logger.info("Created " + outputHtmlFilename);
		
		// wait for window to refresh
		try { Thread.sleep(1000); } catch (InterruptedException ie) { }
		BufferedImage bi = capture(wtd.getHwnd(relWindowEl));
		Image img = bi.getScaledInstance((int) (bi.getWidth() * scale / 100), 
			(int) (bi.getHeight() * scale / 100), java.awt.Image.SCALE_SMOOTH);
		BufferedImage bi2 = new BufferedImage((int) (bi.getWidth() * scale / 100),
			(int) (bi.getHeight() * scale / 100), BufferedImage.TYPE_INT_RGB);
		bi2.getGraphics().drawImage(img, 0, 0, null);
		
		ImageIO.write(bi2, "PNG", new File(outputImageFilename));
		logger.info("Created " + outputImageFilename);

		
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
		  "MSAccessRelationshipCapture " + mavenRelease + "\n" +
		  "Usage: \n" +
		  "  java " + MSAccessRelationshipCapture.class.getName() + " [options]\n" +
		  "where [options] are:\n" +
		  " -h -?     displays this helptext\n" +
		  " -oi file  output image\n" +
		  " -oh file  output html\n";
	}

	
	/** Command-line interface.
	 * 
	 * <p>See the class javadocs for more information
	 *
	 * @param args command-line arguments
	 */
	public static void main(String args[]) throws ParserConfigurationException, TransformerException, IOException, AWTException {
		MSAccessRelationshipCapture msarc = new MSAccessRelationshipCapture();
		try {
			Properties log4jProps = null;
			try {
				log4jProps = new Properties();
				log4jProps.load(new FileInputStream(new File("log4j.properties")));
			} catch (Exception e) {
				log4jProps = null;
			}
			
			Log4j2CliConfiguration lcc = new Log4j2CliConfiguration();
			lcc.init("[MSARAutomator] ", log4jProps);
			int argIndex = 0;
	
			if (args.length < 1) { 
				System.out.println(usage());
				throw new IllegalArgumentException("Expected target image and html filename");
			}
			while (argIndex < args.length && args[argIndex].startsWith("-")) {
				if (args[argIndex].startsWith("-oi")) {
					msarc.setOutputImageFilename(args[argIndex+1]);
					argIndex += 2;
				} else if (args[argIndex].equals("-oh")) {
					msarc.setOutputHtmlFilename(args[argIndex+1]);
				    argIndex += 2;
				} else if (args[argIndex].equals("-os")) {
					msarc.setScale(Long.parseLong(args[argIndex+1]));
				    argIndex += 2;

				} else {
					System.out.println(usage());
					throw new IllegalArgumentException("Unknown switch '" + args[argIndex] + "' supplied");
				}
			}
			
			msarc.logger.debug("log4j.properties " + (log4jProps == null ? "not loaded; using defaults" : "loaded" ));
			
			//msarc.setOutputImageFilename("C:\\msaccess.png");
			//msarc.setOutputHtmlFilename("C:\\msaccess.html");
			msarc.getRelationshipHtml();
			
		} catch (Exception e) {
			msarc.logger.error("Exception in main", e);
			System.exit(1);
		}
		
		System.exit(0);
		
	}
	
	public static Properties getBuildProperties() throws IOException {
		InputStream is = MSAccessRelationshipCapture.class.getClassLoader().getResourceAsStream("build.properties");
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

