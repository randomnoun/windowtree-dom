package com.randomnoun.common.jna;

/* (c) 2013 randomnoun. All Rights Reserved. This work is licensed under a
 * BSD Simplified License. (http://www.randomnoun.com/bsd-simplified.html)
 */

import java.util.Arrays;
import java.util.List;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.Union;
import com.sun.jna.win32.W32APIOptions;

public interface User32 extends com.sun.jna.platform.win32.User32 {
	
	User32 INSTANCE = (User32) Native.loadLibrary("user32", User32.class,
			W32APIOptions.DEFAULT_OPTIONS);
	
    // from http://javadevelopersdiary.blogspot.com/2008/03/call-findwindow-method-of-user32dll.html
    HWND GetParent(HWND hWnd);

    // from http://stackoverflow.com/questions/4433994/java-window-image
    public HDC GetWindowDC(HWND hWnd);
    public boolean GetClientRect(HWND hWnd, RECT rect);
    
    public static final DWORD GW_OWNER = new DWORD(4);
    
    public static final int WM_GETTEXT = 0xD;
    
    public static final int LVM_FIRST               = 0x1000;      // ListView messages
    public static final int TV_FIRST                = 0x1100;      // TreeView messages
    public static final int HDM_FIRST               = 0x1200;      // Header messages
    public static final int TCM_FIRST               = 0x1300;      // Tab control messages

    public static final int LVM_GETITEMCOUNT        = (LVM_FIRST + 4);
    public static final int LVM_GETITEMTEXT         = (LVM_FIRST + 4);
    
    public static final int LVM_GETITEMTEXTA        = (LVM_FIRST + 45);
    public static final int LVM_GETITEMTEXTW        = (LVM_FIRST + 115);

    // from http://files.codes-sources.com/fichier.aspx?id=45735&f=src%2Forg%2Fhypik%2Fwebcamlib%2Fjna%2FUser32.java&lang=en
    
    /**
    * Send a message to the win32 control identified by hwnd.
    *
    * @param hwnd
    * The handle to the win32 control.
    * @param msg
    * The given message.
    * @param wParam
    * A word parameter.
    * @param lParam
    * An long parameter.
    * @return A code.
    */
    public LRESULT SendMessageA(HWND hWnd, int msg, WPARAM wParam, LPARAM lParam);

    /**
    * Send a message to the win32 control identified by hwnd.
    *
    * @param hwnd
    * The handle to the win32 control.
    * @param wMsg
    * The given message.
    * @param wParam
    * A word parameter.
    * @param lParam
    * An string parameter.
    * @return A code.
    */
    public int SendMessageA(HWND hWnd, int wMsg, WPARAM wParam, String lParam);

    /**
    * Send a message to the win32 control identified by hwnd.
    *
    * @param hwnd
    * The handle to the win32 control.
    * @param wMsg
    * The given message.
    * @param wParam
    * A word parameter. Usually is the length of the memory pointed.
    * @param pointer
    * A pointer.
    * @return A code.
    */
    public int SendMessageA(HWND hWnd, int wMsg, WPARAM wParam, Pointer pointer);
    
    public int SendMessage(HWND hWnd, int wMsg, WPARAM wParam, Pointer pointer);

    /**
    * Define the window position.
    *
    * @param hwnd
    * The handle to the window.
    * @param hWndInsertAfter
    * A control handle reference position.
    * @param x
    * The x position of the window.
    * @param y
    * The y position of the window.
    * @param cx
    * Unknown yet. Idea ?
    * @param cy
    * Unknown yet. Idea ?
    * @param wFlags
    * A flag.
    * @return A code.
    */
    public int SetWindowPos(HWND hWnd, int hWndInsertAfter, int x, int y,
    int cx, int cy, int wFlags);

    /**
    * Destroy the given window.
    *
    * @param hwnd
    * The window indentifier.
    * @return True if destroy succeed, false otherwise.
    */
    public boolean DestroyWindow(HWND hWnd);

    // from swt's OS.java:
    public static final int BM_CLICK = 0xf5;
    public static final int BM_GETCHECK = 0xf0;
    public static final int BM_SETCHECK = 0xf1;
    public static final int BM_SETIMAGE = 0xf7;
    public static final int BM_SETSTYLE = 0xf4;
    public static final int CBS_AUTOHSCROLL = 0x40;
    public static final int CBS_DROPDOWN = 0x2;
    public static final int CBS_DROPDOWNLIST = 0x3;
    public static final int CBS_CHECKEDNORMAL = 5;
    public static final int CBS_MIXEDNORMAL = 9;
    public static final int CBS_NOINTEGRALHEIGHT = 0x400;
    public static final int CBS_SIMPLE = 0x1;
    public static final int CBS_UNCHECKEDNORMAL = 1;
    public static final int CBS_CHECKEDDISABLED = 8;
    public static final int CBS_CHECKEDHOT = 6;
    public static final int CBS_CHECKEDPRESSED = 7;
    public static final int CBS_MIXEDDISABLED = 0;
    public static final int CBS_MIXEDHOT = 0;
    public static final int CBS_MIXEDPRESSED = 0;
    public static final int CBS_UNCHECKEDDISABLED = 4;
    public static final int CBS_UNCHECKEDHOT = 2;
    public static final int CBS_UNCHECKEDPRESSED = 3;
    public static final int CB_ADDSTRING = 0x143;
    public static final int CB_DELETESTRING = 0x144;
    public static final int CB_ERR = 0xffffffff;
    public static final int CB_ERRSPACE = 0xfffffffe;
    public static final int CB_FINDSTRINGEXACT = 0x158;
    public static final int CB_GETCOUNT = 0x146;
    public static final int CB_GETCURSEL = 0x147;
    public static final int CB_GETDROPPEDCONTROLRECT = 0x152;
    public static final int CB_GETDROPPEDSTATE = 0x157;
    public static final int CB_GETDROPPEDWIDTH = 0x015f;
    public static final int CB_GETEDITSEL = 0x140;
    public static final int CB_GETHORIZONTALEXTENT = 0x015d;
    public static final int CB_GETITEMHEIGHT = 0x154;
    public static final int CB_GETLBTEXT = 0x148;
    public static final int CB_GETLBTEXTLEN = 0x149;
    public static final int CB_INSERTSTRING = 0x14a;
    public static final int CB_LIMITTEXT = 0x141;
    public static final int CB_RESETCONTENT = 0x14b;
    public static final int CB_SELECTSTRING = 0x14d;
    public static final int CB_SETCURSEL = 0x14e;
    public static final int CB_SETDROPPEDWIDTH= 0x0160;
    public static final int CB_SETEDITSEL = 0x142;
    public static final int CB_SETHORIZONTALEXTENT = 0x015e;
    public static final int CB_SETITEMHEIGHT = 0x0153;
    public static final int CB_SHOWDROPDOWN = 0x14f;
    
    /* Flag used on WinCE */
    // static final int SYS_COLOR_INDEX_FLAG = OS.IsWinCE ? 0x40000000 : 0x0;
    static final int SYS_COLOR_INDEX_FLAG = 0x0;
    
    public static final int COLOR_3DDKSHADOW = 0x15 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_3DFACE = 0xf | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_3DHIGHLIGHT = 0x14 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_3DHILIGHT = 0x14 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_3DLIGHT = 0x16 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_3DSHADOW = 0x10 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_ACTIVECAPTION = 0x2 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_BTNFACE = 0xf | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_BTNHIGHLIGHT = 0x14 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_BTNSHADOW = 0x10 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_BTNTEXT = 0x12 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_CAPTIONTEXT = 0x9 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_GRADIENTACTIVECAPTION = 0x1b | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_GRADIENTINACTIVECAPTION = 0x1c | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_GRAYTEXT = 0x11 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_HIGHLIGHT = 0xd | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_HIGHLIGHTTEXT = 0xe | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_HOTLIGHT = 26 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_INACTIVECAPTION = 0x3 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_INACTIVECAPTIONTEXT = 0x13 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_INFOBK = 0x18 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_INFOTEXT = 0x17 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_MENU = 0x4 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_MENUTEXT = 0x7 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_SCROLLBAR = 0x0 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_WINDOW = 0x5 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_WINDOWFRAME = 0x6 | SYS_COLOR_INDEX_FLAG;
    public static final int COLOR_WINDOWTEXT = 0x8 | SYS_COLOR_INDEX_FLAG;
    public static final int EM_CANUNDO = 0xc6;
    public static final int EM_CHARFROMPOS = 0xd7;
    public static final int EM_DISPLAYBAND = 0x433;
    public static final int EM_GETFIRSTVISIBLELINE = 0xce;
    public static final int EM_GETLIMITTEXT = 0xd5;
    public static final int EM_GETLINE = 0xc4;
    public static final int EM_GETLINECOUNT = 0xba;
    public static final int EM_GETMARGINS = 0xd4;
    public static final int EM_GETPASSWORDCHAR = 0xd2;
    public static final int EM_GETSCROLLPOS = 0x4dd;
    public static final int EM_GETSEL = 0xb0;
    public static final int EM_LIMITTEXT = 0xc5;
    public static final int EM_LINEFROMCHAR = 0xc9;
    public static final int EM_LINEINDEX = 0xbb;
    public static final int EM_LINELENGTH = 0xc1;
    public static final int EM_LINESCROLL = 0xb6;
    public static final int EM_POSFROMCHAR = 0xd6;
    public static final int EM_REPLACESEL = 0xc2;
    public static final int EM_SCROLLCARET = 0xb7;
    public static final int EM_SETBKGNDCOLOR = 0x443;
    public static final int EM_SETLIMITTEXT = 0xc5;
    public static final int EM_SETMARGINS = 211;
    public static final int EM_SETOPTIONS = 0x44d;
    public static final int EM_SETPARAFORMAT = 0x447;
    public static final int EM_SETPASSWORDCHAR = 0xcc;
    public static final int EM_SETCUEBANNER = 0x1500 + 1;
    public static final int EM_SETREADONLY = 0xcf;
    public static final int EM_SETSEL = 0xb1;
    public static final int EM_SETTABSTOPS = 0xcb;
    public static final int EM_UNDO = 199;

    // more stuff
    public HWND GetWindow(HWND hWnd, int cmd);
    //public BOOL SetKeyboardState(byte[] ks); // pointer to 256-byte array
    
    public short /*SHORT*/ VkKeyScan(/*TCHAR*/char ch);
    // public int GetCurrentThreadId(); // this is in kernel32.dll
    public boolean AttachThreadInput(DWORD idAttach, DWORD idAttachTo, boolean fAttach);
    
    /* all this appears to be in User32 now anyway
    boolean ShowWindow(HWND hWnd, int nCmdShow);
    boolean SetForegroundWindow(HWND hWnd);

    // more stuff
    public static final int GW_OWNER = 4;
    public HWND GetWindow(HWND hWnd, int cmd);
    //public BOOL SetKeyboardState(byte[] ks); // pointer to 256-byte array
    
    public short / * SHORT * / VkKeyScan( / * TCHAR * / char ch);
    public DWORD GetCurrentThreadId();
    public boolean AttachThreadInput(DWORD idAttach, DWORD idAttachTo, boolean fAttach);

    // from http://markmail.org/message/5ruaeprlhqhxljor
    public int SendInput(int nInputs, INPUT[] pInputs, int cbSize);
    public boolean IsWindowEnabled(HWND hwnd);

    */
    

    /* from JNAerator */
    /**
     * This file was autogenerated by <a href="http://jnaerator.googlecode.com/">JNAerator</a>,<br>
     * a tool written by <a href="http://ochafik.com/">Olivier Chafik</a> that <a href="http://code.google.com/p/jnaerator/wiki/CreditsAndLicense">uses a few opensource projects.</a>.<br>
     * For help, please visit <a href="http://nativelibs4java.googlecode.com/">NativeLibs4Java</a> , <a href="http://rococoa.dev.java.net/">Rococoa</a>, or <a href="http://jna.dev.java.net/">JNA</a>.
 * 
     */
    public static class LVITEMW extends Structure {

    	public int mask;
    	public int iItem;
    	public int iSubItem;
    	public int state;
    	public int stateMask;
    	/// C type : LPWSTR
    	public Pointer pszText; // because this will work. perhaps should be String or char[]
    	public int cchTextMax;
    	public int iImage;
    	/// C type : LPARAM
    	public LPARAM lParam;
    	public int iIndent;
    	/// is in  http://msdn.microsoft.com/en-us/library/aa929004.aspx
    	//public int iGroupId;
    	public static class ByReference extends LVITEMW implements Structure.ByReference {
    		
    	};
    	public static class ByValue extends LVITEMW implements Structure.ByValue {
    		
    	}
		@Override
		protected List getFieldOrder() {
            return Arrays.asList(new String[] { "mask", "iItem", "iSubItem", "state", "stateMask", "pszText", "cchTextMax", "iImage", "lParam", "iIndent" });
        }		
		
    }


}
