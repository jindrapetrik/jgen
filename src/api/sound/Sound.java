package com.iv.flash.api.sound;

import com.iv.flash.api.*;
import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import java.io.PrintStream;

/**
 * Sound base class 
 *
 * @author James Taylor
 *
 */

public abstract class Sound extends FlashDef 
{
    public static final int COMPRESS_NONE  = 0;
    public static final int COMPRESS_ADPCM = 1;
    public static final int COMPRESS_MP3   = 2;

    public static final int RATE_5_5 = 0;
    public static final int RATE_11  = 1;
    public static final int RATE_22  = 2;
    public static final int RATE_44  = 3;

    protected int compressFormat;
    protected int rate;
    protected boolean isSample16bit;
    protected boolean isStereo;
    protected int sampleCount;

    public int getTag() 
    {
        return Tag.DEFINESOUND;
    }

    public void printContent( PrintStream out, String indent ) 
    {
        out.println( indent+"Sound: id="+getID()+", name='"+getName()+"'" );
    }

    public boolean isConstant() 
    {
        return true;
    }

    protected FlashItem copyInto( FlashItem item, ScriptCopier copier ) 
    {
        super.copyInto( item, copier );

        ( (Sound) item ).compressFormat = compressFormat;
        ( (Sound) item ).rate = rate;
        ( (Sound) item ).isSample16bit = isSample16bit;
        ( (Sound) item ).isStereo = isStereo;
        ( (Sound) item ).sampleCount = sampleCount;

        return item;
    }

    public abstract void write( FlashOutput fob );
}
