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

package com.iv.flash.util;

import java.util.*;

/**
 * Resources
 * <P>
 * Resource key has to have digit in first character from 1 to 4.
 * This digit specifies verbose level with 1 being less verbose.
 *
 * @author Dmitry Skavish
 */
public class Resource extends ListResourceBundle {

    public static final String
        INFINITELOOP        = "4_000",
        GENCMDERR           = "2_001",
        UNKNOWNTAG          = "4_002",
        UNKNOWNGENTEXT      = "4_003",
        CMDNOTFOUND         = "1_004",
        CMDNOTCREATED       = "1_005",
        ERRCMDFILEREAD      = "1_006",
        CMDSCRIPTNOTFOUND   = "1_007",
        INVALRATEVALUE      = "1_008",
        INVALURL            = "1_009",
        ERRDATAREAD         = "1_00a",
        INVALDATASOURCE     = "1_00b",
        INVALALPHA          = "1_00c",
        COLNOTFOUNDCMD      = "1_00d",
        ERRPARSETEMPLATE    = "1_00e",
        CANTREADHEADER      = "1_00f",
        ILLEGALHEADER       = "1_010",
        FILETOOSHORT        = "1_011",
        FILETOOBIG          = "1_012",
        ERRWRITINGFILE      = "1_013",
        ERRREADINGFILE      = "1_014",
        FILENOTFOUND        = "1_015",
        UNKNOWNERROR        = "1_016",
        STR                 = "1_017",
        REENCODINGJPEG      = "2_018",
        INVLEXTERNALFONT    = "1_019",
        CLIPORDEFSYM        = "1_01a",
        ROWSORCOLS          = "1_01b",
        BORDERTOOTHICK      = "1_01c",
        PROCESSREQUEST      = "2_01d",
        ERRREADINGGIF       = "1_01e",
        ERRREADINGJPG       = "1_01f",
        ERRDOCMD            = "1_020",
        ERRREADINGPNG       = "1_021",
        UNSUPMEDIA          = "1_022",
        NOTEXT              = "1_023",
        CONNECTINGTO        = "1_024",
        RETRIEVINGCONTENT   = "1_025",
        INVLMP3LAYER        = "1_026",
        INVLMP3             = "1_027",
        INVLMP3FREQUENCY    = "1_028",
        NOGRAPHCONTEXT      = "1_029",
        NOMATCHINGCONTEXTS  = "1_02a",
        EXPECTSTDCONTEXT    = "1_02b",
        CANTCREATELOGFILE   = "1_02c",
        CANTWRITELOGFILE    = "1_02d",
        ERRSETPROPERTY      = "1_02e",
        CANTLOADPROPERTIES  = "1_02f",
        CANTLOADSYSPROPS    = "1_030",
        SQLQUERY            = "2_031",
        BADHIGHORLOW        = "1_032",
        PROCESSERROR        = "1_033",
        REQUESTFROM         = "2_034",
        COLNOTFOUNDCMD1     = "1_035",
        RESCALINGJPEG       = "2_036",
        JSERROR             = "2_037";

    private static final Object[][] contents = {
        {INFINITELOOP        , "Infinite loop in script processing"},
        {GENCMDERR           , "Generator command '&0' can be applied to instance only"},
        {UNKNOWNTAG          , "Unknown tag &0 found"},
        {UNKNOWNGENTEXT      , "Unknown generator text subtag &0 found"},
        {CMDNOTFOUND         , "Generator Command '&0' not found"},
        {CMDNOTCREATED       , "Error creating Generator Command '&0'"},
        {ERRCMDFILEREAD      , "Error reading file '&0' in command &1"},
        {CMDSCRIPTNOTFOUND   , "Script '&0' not found in command &1"},
        {INVALRATEVALUE      , "Invalid rate &0 in command SetMovieParameters"},
        {INVALURL            , "Invalid url '&0'"},
        {ERRDATAREAD         , "Error reading data from datasource '&0' in command &1"},
        {INVALDATASOURCE     , "Invalid datasource '&0' in command &1"},
        {INVALALPHA          , "Invalid percent value &0 in command &1"},
        {COLNOTFOUNDCMD      , "Command &0: Column &1 not found in datasource &2"},
        {COLNOTFOUNDCMD1     , "Command &0: One of the following columns are required in datasource: &1"},
        {ERRPARSETEMPLATE    , "Error parsing template '&0'"},
        {CANTREADHEADER      , "Cannot read the header of template '&0'"},
        {ILLEGALHEADER       , "Template '&0' has illegal header - not a Shockwave Flash File"},
        {FILETOOSHORT        , "Template '&0' size is too short"},
        {FILETOOBIG          , "Template '&0' too big to fit into memory"},
        {ERRWRITINGFILE      , "Error writing file '&0'"},
        {ERRREADINGFILE      , "Error reading file '&0'"},
        {FILENOTFOUND        , "File '&0' not found"},
        {UNKNOWNERROR        , "Unexpected exception caught, please send the log file to developers"},
        {STR                 , "'&0'"},
        {REENCODINGJPEG      , "reEncoding JPEG image with quality &0"},
        {RESCALINGJPEG       , "reScaling JPEG image with quality &2, new width=&0, height=&1"},
        {INVLEXTERNALFONT    , "Cannot find any fonts in file '&0'"},
        {CLIPORDEFSYM        , "Table object has to have either Clip column or DefaultSymbol"},
        {ROWSORCOLS          , "Invalid number of rows or columns in command &0"},
        {BORDERTOOTHICK      , "Border is too thick in Table command"},
        {PROCESSREQUEST      , "Processed file '&0', output size &1 bytes, processing time &2ms, total time &3ms"},
        {ERRREADINGGIF       , "Error reading GIF stream"},
        {ERRREADINGJPG       , "Error reading JPEG stream"},
        {ERRDOCMD            , "Error occured in file '&0', movie clip '&1', frame '&2', command '&3':"},
        {ERRREADINGPNG       , "Error reading PNG stream"},
        {UNSUPMEDIA          , "Unsupported media file '&0'"},
        {NOTEXT              , "No text for 'InsertText' command"},
        {CONNECTINGTO        , "Connecting to &0 ..."},
        {RETRIEVINGCONTENT   , "Retrieving content of &0 ..."},
        {INVLMP3LAYER        , "Invalid MP3 - only MPEG Audio Layer 3 supported"},
        {INVLMP3             , "Invalid MP3 header"},
        {INVLMP3FREQUENCY    , "Invalid MP3 frequency - must be 11025Hz, 22050Hz or 44100Hz"},
        {NOGRAPHCONTEXT      , "Current context has no GraphContext ancestor"},
        {NOMATCHINGCONTEXTS  , "No ancestor provided a match for '&0'"},
        {EXPECTSTDCONTEXT    , "Text (tabular) context has been expected"},
        {CANTCREATELOGFILE   , "Cannot create log file"},
        {CANTWRITELOGFILE    , "Cannot write to log file"},
        {ERRSETPROPERTY      , "Please set property 'com.iv.flash.installDir' to the directory where the JGenerator is installed"},
        {CANTLOADPROPERTIES  , "Cannot load properties file"},
        {CANTLOADSYSPROPS    , "Cannot retrieve system properties, using defaults"},
        {SQLQUERY            , "SQL Query \n   driver: &0\n   url: &1\n   user/password: &2/&3\n   query: &4"},
        {BADHIGHORLOW        , "Command &0: Either HIGH or LOW is not extreme value in row &1 of datasource &2"},
        {PROCESSERROR        , "Error processing template '&0'"},
        {REQUESTFROM         , "*\nProcessing request from '&0'"},
        {JSERROR             , "JavaScript: &0"},
    };

    public Object[][] getContents() {
        return contents;
    }

    public static String get( String key ) {
        return bundle.getString(key);
    }

    private static ResourceBundle bundle;

    static {
        bundle = ResourceBundle.getBundle( Resource.class.getName() );
    }

}

