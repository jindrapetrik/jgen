/*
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

import com.iv.flash.parser.*;
import com.iv.flash.api.*;
import com.iv.flash.util.*;
import com.iv.flash.log.*;

public class SetBrightnessCommand extends GenericCommand {

    public SetBrightnessCommand() {}

    public void doCommand( FlashFile file, Context context, Script parent, int frame ) throws IVException {
        String percent = getParameter( context, "percent" );
        double f = 0.0;

        Instance inst = getInstance();
        Script script = inst.getScript();
        file.processScript( script, context );
        if( percent != null ) {
            try {
                f = Double.valueOf(percent).doubleValue();
                if( f < -100.0 || f > 100.0 ) {
                    Log.log("invalAlpha", percent, "SetBrightness");
                    f = 0.0;
                }
            } catch( NumberFormatException e ) {
                Log.log("invalAlpha", percent, "SetBrightness");
                f = 0.0;
            }
        }
        CXForm cx = inst.cxform = new CXForm(true);
        cx.initDefault();
        if( f < 0 ) {
            int ff = (int) ((100.0+f)*256.0/100.0);
            cx.setRedMul(ff);
            cx.setGreenMul(ff);
            cx.setBlueMul(ff);
        } else if( f > 0 ) {
            int ff = (int) (f*256.0/100.0);
            cx.setRedAdd(ff);
            cx.setGreenAdd(ff);
            cx.setBlueAdd(ff);
            ff = 256-ff;
            cx.setRedMul(ff);
            cx.setGreenMul(ff);
            cx.setBlueMul(ff);
        }
    }

}
