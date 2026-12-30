package com.randomnoun.common.jna;

/* (c) 2013 randomnoun. All Rights Reserved. This work is licensed under a
 * BSD Simplified License. (http://www.randomnoun.com/bsd-simplified.html)
 */

import java.nio.IntBuffer;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.W32APIOptions;

public interface Kernel32 extends com.sun.jna.platform.win32.Kernel32 {

    Kernel32 INSTANCE = (Kernel32) Native.loadLibrary("kernel32", Kernel32.class, 
    		W32APIOptions.UNICODE_OPTIONS);

    // from WINNT.H
    public static final int PROCESS_TERMINATE         = (0x0001);
    public static final int PROCESS_CREATE_THREAD     = (0x0002);
    public static final int PROCESS_SET_SESSIONID     = (0x0004);
    public static final int PROCESS_VM_OPERATION      = (0x0008);
    public static final int PROCESS_VM_READ           = (0x0010);
    public static final int PROCESS_VM_WRITE          = (0x0020);
    public static final int PROCESS_DUP_HANDLE        = (0x0040);
    public static final int PROCESS_CREATE_PROCESS    = (0x0080);
    public static final int PROCESS_SET_QUOTA         = (0x0100);
    public static final int PROCESS_SET_INFORMATION   = (0x0200);
    public static final int PROCESS_QUERY_INFORMATION = (0x0400);
    //public static final int PROCESS_ALL_ACCESS        (STANDARD_RIGHTS_REQUIRED | SYNCHRONIZE | 0xFFF);
    
    public static final int MEM_COMMIT       =     0x1000;
    public static final int MEM_RESERVE      =     0x2000;
    public static final int MEM_DECOMMIT     =     0x4000;
    public static final int MEM_RELEASE      =     0x8000;
    public static final int MEM_FREE         =    0x10000;
    public static final int MEM_PRIVATE      =    0x20000;
    public static final int MEM_MAPPED       =    0x40000;
    public static final int MEM_RESET        =    0x80000;
    public static final int MEM_TOP_DOWN     =   0x100000;
    public static final int MEM_4MB_PAGES    = 0x80000000;

    
	/**
	 * Original signature : <code>int VirtualAllocEx(HANDLE, LPVOID, DWORD, DWORD, DWORD)</code><br>
	 * although LPVOID on the web
	 * <i>native declaration : line 35</i>
	 */
	Pointer VirtualAllocEx(HANDLE handle, Pointer lpAddress, int dwSize, int flAllocationType, int flProtect);
	
	/**
	 * Original signature : <code>int VirtualFreeEx(HANDLE, LPVOID, DWORD, DWORD)</code><br>
	 * although BOOL on the web
	 * <i>native declaration : line 46</i>
	 */
	boolean VirtualFreeEx(HANDLE handle, Pointer lpAddress, int dwSize, int dwFreeType);
	/**
	 * Original signature : <code>int WriteProcessMemory(HANDLE, LPVOID, LPVOID, DWORD, LPDWORD)</code><br>
	 * <i>native declaration : line 56</i><br>
	 * @deprecated use the safer methods {@link #WriteProcessMemory(com.sun.jna.Pointer, com.sun.jna.Pointer, com.sun.jna.Pointer, int, java.nio.IntBuffer)} and {@link #WriteProcessMemory(com.sun.jna.Pointer, com.sun.jna.Pointer, com.sun.jna.Pointer, int, com.sun.jna.ptr.IntByReference)} instead
	 */
	@Deprecated 
	boolean WriteProcessMemory(HANDLE handle, Pointer lpBaseAddress, Pointer lpBuffer, int nSize, IntByReference lpNumberOfBytesWritten);
	/**
	 * Original signature : <code>int WriteProcessMemory(HANDLE, LPVOID, LPVOID, DWORD, LPDWORD)</code><br>
	 * <i>native declaration : line 56</i>
	 */
	boolean WriteProcessMemory(HANDLE handle, Pointer lpBaseAddress, Pointer lpBuffer, int nSize, IntBuffer lpNumberOfBytesWritten);
	/**
	 * Original signature : <code>int ReadProcessMemory(HANDLE, LPCVOID, LPVOID, DWORD, LPDWORD)</code><br>
	 * <i>native declaration : line 68</i><br>
	 * @deprecated use the safer methods {@link #ReadProcessMemory(com.sun.jna.Pointer, com.sun.jna.Pointer, com.sun.jna.Pointer, int, java.nio.IntBuffer)} and {@link #ReadProcessMemory(com.sun.jna.Pointer, com.sun.jna.Pointer, com.sun.jna.Pointer, int, com.sun.jna.ptr.IntByReference)} instead
	 */
	// char[] was Pointer; who knows, this might work
	@Deprecated 
	boolean ReadProcessMemory(HANDLE handle, Pointer lpBaseAddress, Pointer lpBuffer, int nSize, IntByReference lpNumberOfBytesRead);
	/**
	 * Original signature : <code>int ReadProcessMemory(HANDLE, LPCVOID, LPVOID, DWORD, LPDWORD)</code><br>
	 * <i>native declaration : line 68</i>
 * 
	 */
	boolean ReadProcessMemory(HANDLE handle, Pointer lpBaseAddress, Pointer lpBuffer, int nSize, IntBuffer lpNumberOfBytesRead);
	
}
