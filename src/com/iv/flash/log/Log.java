/*
 * $Id$
 *
 * ===========================================================================
 *
 * The JGenerator Software License, Version 1.0
 *
 * Copyright (c) 2000 Dmitry Skavish (skavish@usa.net). All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in
 *    the documentation and/or other materials provided with the
 *    distribution.
 *
 * 3. The end-user documentation included with the redistribution, if
 *    any, must include the following acknowlegement:
 *    "This product includes software developed by Dmitry Skavish
 *     (skavish@usa.net, http://www.flashgap.com/)."
 *    Alternately, this acknowlegement may appear in the software itself,
 *    if and wherever such third-party acknowlegements normally appear.
 *
 * 4. The name "The JGenerator" must not be used to endorse or promote
 *    products derived from this software without prior written permission.
 *    For written permission, please contact skavish@usa.net.
 *
 * 5. Products derived from this software may not be called "The JGenerator"
 *    nor may "The JGenerator" appear in their names without prior written
 *    permission of Dmitry Skavish.
 *
 * THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED
 * WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES
 * OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED.  IN NO EVENT SHALL DMITRY SKAVISH OR THE OTHER
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF
 * USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT
 * OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 *
 */

package com.iv.flash.log;

import com.iv.flash.api.*;
import com.iv.flash.util.*;
import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Logger
 *
 * @author Dmitry Skavish
 */
public class Log {

    public static final int VERBOSE_HIGH   = 3;
    public static final int VERBOSE_MEDIUM = 2;
    public static final int VERBOSE_LOW    = 1;
    public static final int VERBOSE_NONE   = 0;

    private static int verboseLevel = VERBOSE_HIGH;
    private static Logger logger;
    private static PrintWriter err = new PrintWriter( System.err, true );
    private static String logFileName;

    /**
     * Sets log to console
     */
    public static void setLogToConsole() {
        setLogger( new ConsoleLogger() );
    }

    /**
     * Sets log to file
     * <P>
     * File specified in property com.iv.flash.logFile
     *
     * @param commit true - immediate commit to file, false - delayed commit
     */
    public static void setLogToFile( boolean commit ) {
        setLogToFile(PropertyManager.getProperty( "com.iv.flash.logFile", "logs/generator.log" ), commit);
    }

    /**
     * Sets log to file
     * <P>
     * File specified in property com.iv.flash.logFile
     *
     * @param commit true - immediate commit to file, false - delayed commit
     */
    public static void setLogToFile( String fileName, boolean commit ) {
        setLogger( new FileLogger(fileName, commit) );
    }

    /**
     * Sets custom logger
     *
     * @param customLogger custom logger
     */
    public static void setLogger( Logger customLogger ) {
        logger = customLogger;
    }

    /**
     * Logs message specified by its resource key
     *
     * @param key    resource key
     * @return message which has been logged
     */
    public static String log( String key ) {
        return _log( getMessage( key, null ) );
    }

    /**
     * Logs message specified by its resource key
     *
     * @param key    resource key
     * @param p0     parameter
     * @return message which has been logged
     */
    public static String log( String key, Object p0 ) {
        return _log( getMessage( key, new Object[] { p0 } ) );
    }

    /**
     * Logs message specified by its resource key
     *
     * @param key    resource key
     * @param p0     parameter
     * @param p1     parameter
     * @return message which has been logged
     */
    public static String log( String key, Object p0, Object p1 ) {
        return _log( getMessage( key, new Object[] { p0, p1 } ) );
    }

    /**
     * Logs message specified by its resource key
     *
     * @param key    resource key
     * @param p0     parameter
     * @param p1     parameter
     * @param p2     parameter
     * @return message which has been logged
     */
    public static String log( String key, Object p0, Object p1, Object p2 ) {
        return _log( getMessage( key, new Object[] { p0, p1, p2 } ) );
    }

    /**
     * Logs message specified by its resource key
     *
     * @param key    resource key
     * @param p      array of parameters
     * @return message which has been logged
     */
    public static String log( String key, Object[] p ) {
        return _log( getMessage( key, p ) );
    }

    /**
     * Logs IVException
     * <P>
     * IVException contains message with parameters inside
     * and probably nested exception
     *
     * @param e      exception to log
     * @return message which has been logged
     */
    public static String log( IVException e ) {
        String key = e.getMessageKey();
        Object[] parms = e.getParameters();
        String msg = log( key, parms );
        Exception nested = e.getNestedException();
        if( nested != null ) msg += log( nested );
        return msg;
    }

    /**
     * Logs Exception
     *
     * @param e      exception to log
     * @return message which has been logged
     */
    public static String log( Exception e ) {
        if( e instanceof IVException ) return log( (IVException) e );
        ByteArrayOutputStream bas = new ByteArrayOutputStream();
        PrintWriter pw = new PrintWriter( bas, true );
        pw.println( e.getLocalizedMessage() );
        if( verboseLevel >= VERBOSE_HIGH ) {
            e.printStackTrace( pw );
        }
        pw.close();
        return _log( bas.toString() );
    }

    /**
     * Logs exception as message specified by its resource key
     *
     * @param e      exception to log
     * @param key    resource key
     * @return message which has been logged
     */
    public static String log( Exception e, String key ) {
        return log( key ) + log( e );
    }

    /**
     * Logs exception as message specified by its resource key
     *
     * @param e      exception to log
     * @param key    resource key
     * @param p0     parameter
     * @return message which has been logged
     */
    public static String log( Exception e, String key, Object p0 ) {
        return log( key, p0 ) + log( e );
    }

    /**
     * Logs exception as message specified by its resource key
     *
     * @param e      exception to log
     * @param key    resource key
     * @param p0     parameter
     * @param p1     parameter
     * @return message which has been logged
     */
    public static String log( Exception e, String key, Object p0, Object p1 ) {
        return log( key, p0, p1 ) + log( e );
    }

    /**
     * Logs exception as message specified by its resource key
     *
     * @param e      exception to log
     * @param key    resource key
     * @param p0     parameter
     * @param p1     parameter
     * @param p2     parameter
     * @return message which has been logged
     */
    public static String log( Exception e, String key, Object p0, Object p1, Object p2 ) {
        return log( key, p0, p1, p2 ) + log( e );
    }

    /**
     * Logs exception as message specified by its resource key
     *
     * @param e      exception to log
     * @param key    resource key
     * @param p      array of parameters
     * @return message which has been logged
     */
    public static String log( Exception e, String key, Object[] p ) {
        return log( key, p ) + log( e );
    }

    /**
     * Prints specified message to console
     *
     * @param msg    specified message
     */
    public static void err( String msg ) {
        System.err.println( msg );
    }

    /**
     * Prints specified exception to console
     *
     * @param e      specified Exception
     */
    public static void err( Exception e ) {
        System.err.println( e.getLocalizedMessage() );
        e.printStackTrace(System.err);
    }

    /**
     * Prints specified exception and message to console
     *
     * @param e      specified Exception
     * @param msg    specified message
     */
    public static void err( Exception e, String msg ) {
        err( msg );
        err( e );
    }

    /* ------------------------------------------------------------------------------- */

    public static String getMessage( String key, Object[] parms ) {
        if( key == null ) return null;
        if( key.charAt(0)-'0' > verboseLevel ) return null;

        String msg = Resource.get( key );
        if( msg == null ) {
            return "Log Error: Message with key '"+key+"' not found";
        }
        if( parms == null || parms.length == 0 ) return msg;

        StringBuffer sb = new StringBuffer( msg.length() );
        for( int i=0; i<msg.length(); i++ ) {
            char ch = msg.charAt(i);
            if( ch == '&' ) {
                i++;
                ch = msg.charAt(i);
                if( ch == '&' ) {
                    sb.append(ch);
                } else {
                    int idx = ch-'0';
                    if( idx < 0 || idx >= parms.length ) {
                        sb.append("<error>");
                    } else {
                        if( parms[idx] != null ) {
                            sb.append( parms[idx].toString() );
                        }
                    }
                }
            } else {
                sb.append(ch);
            }
        }
        return new String(sb);
    }

    private static String _log( String msg ) {
        if( msg == null || msg.length() == 0 ) return "";
        logger.log(msg);
        return msg + Util.lineSeparator;
    }

    static {
        // verbose level
        verboseLevel = PropertyManager.getIntProperty( "com.iv.flash.verbose", 0 );
    }

}
