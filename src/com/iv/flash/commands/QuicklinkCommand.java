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

package com.iv.flash.commands;

import com.iv.flash.api.FlashFile;
import com.iv.flash.api.Script;
import com.iv.flash.api.action.DoAction;
import com.iv.flash.api.action.Program;
import com.iv.flash.context.Context;
import com.iv.flash.util.IVException;
import com.iv.flash.util.Log;
import com.iv.flash.util.UrlDataSource;

import java.io.IOException;

/** Quicklink JGenerator Object
 * @author  William L. Thomson Jr.
 * @company Obsidian-Studios Inc.
 * @version 1.0
 * @date December 18, 2002
 */

public class QuicklinkCommand extends GenericCommand {

   public void doCommand (FlashFile flashFile,Context context,Script script, int frameNum) {
        String dataSource = getParameter(context,"dataSource", "");
        if(dataSource.equals("")) Log.error("JQuicklink Object Error\nNo data source was entered in authoring environment.");
        String[][] data = null;
        try {
            UrlDataSource urlDataSource = new UrlDataSource(dataSource,flashFile);
            data = urlDataSource.getData();
            int quicklink_column = findColumn("Title",data);
            int url_column = findColumn("Url",data);
            int window_column = findColumn("Window",data);
            if(quicklink_column==-1) Log.error("JQuicklink Object Error\nQuicklink column was not found in data.");
            else if(url_column==-1) Log.error("JQuicklink Object Error\nUrl column was not found in data.");
            else if(window_column==-1) Log.error("JQuicklink Object Error\nCWindow column was not found in data.");
            else if(context.getValue("quicklink")!=null) {
                String quicklink = context.getValue("quicklink");
                for(int i=1;i<data.length;i++) {
                    if(quicklink.equals(data[i][quicklink_column].trim())){
                        Program program = new Program();
                        DoAction doAction = new DoAction(program);
                        program.getURL(data[i][url_column].trim(),data[i][window_column].trim());
                        script.getFrameAt(0).addFlashObject(doAction);
                        break;
                    }
                }
            }
        } catch (IVException ive) {
            Log.error("JQuicklink Object Error\nCould not Parse the datasource into a multi-dimensional array :\n"+ive);
        } catch (IOException ioe) {
            Log.error("JQuicklink Object Error\nCould not Parse the datasource into a multi-dimensional array :\n"+ioe);
        }
    }
}
