package com.iv.flash.commands;

import com.iv.flash.api.*;
import com.iv.flash.api.image.LLBitmap;
import com.iv.flash.api.shape.FillStyle;
import com.iv.flash.api.shape.Shape;
import com.iv.flash.context.Context;
import com.iv.flash.gif.*;
import com.iv.flash.url.IVUrl;
import com.iv.flash.util.*;

import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.io.InputStream;

public class InsertAnimatedGifCommand extends GenericCommand {

    public InsertAnimatedGifCommand() {
    }

    public void doCommand(
            FlashFile file
            , Context context
            , Script parent
            , int frame
            ) throws IVException {
        // Get the command instance
        Instance inst = getInstance();

        // Get the name of the image being inserted.
        String gif_file_name = getParameter(context, "name", "").toLowerCase();

        // Make sure that the user has specified something for the image.
        if( gif_file_name.equals("")
                || !gif_file_name.endsWith(".gif") ) {
            throw new IVException("Incorrect gif_file_name"
                                  , new Object[]{"gif_file_name", getCommandName()});
        }

/*
    // Get the variables from the Context.
    int scale = 20;
    int xpos 	 = getIntParameter(context, "xpos", 0) * scale;
    int ypos 	 = getIntParameter(context, "ypos", 20) * scale;
    boolean crop = getBoolParameter( context, "crop", true );
    int xoff = getIntParameter(context, "xoff", 0) * scale;
    int yoff = getIntParameter(context, "yoff", 0) * scale;
    int width = getIntParameter(context, "width", 640) * scale;
    int height = getIntParameter(context, "height", 460) * scale;
    double xscale = (double) getIntParameter(context, "xscale", 100) / 100.0;
    double yscale = (double) getIntParameter(context, "yscale", 100) / 100.0;
    String instancename = getParameter(context, "instancename", "");
*/

        // Add the media file to the flash file resources
        FlashFile flash_file = null;
        try {
            flash_file = addExternalMedia(file, gif_file_name);
        } catch( IOException e ) {
            throw new IVException(Resource.ERRCMDFILEREAD
                                  , new Object[]{gif_file_name, getCommandName()}, e);
        } catch( GifException e ) {
            throw new IVException(Resource.ERRCMDFILEREAD
                                  , new Object[]{gif_file_name, getCommandName()}, e);
        }

        Script script = null;
        // insert flash movie
        synchronized( flash_file ) {
            script = flash_file.getMainScript();
            script.resetMain();
        }

        inst.setScript(script);
    }

    static FlashFile createSwfFromGif( FlashFile file, String file_name, FlashBuffer fbuf )
            throws IOException, GifException {
        file_name = Util.translatePath(file_name);
        int index = file_name.lastIndexOf(Util.fileSeparator);
        String dir = "";
        if( index>=0 ) {
            dir = file_name.substring(0, index);
            file_name = file_name.substring(index + 1);
        }

        // Read the image file
        GifImage gif_image = new GifImage();
        gif_image.read(fbuf.getInputStream());

        // Get the images
        GifTableBasedImage[] images = gif_image.getAllImages();

        // Setup the swf (flash file) to hold them
        FlashFile swf = new FlashFile();
        swf.setFileName(file_name);
        swf.setFileDir(dir);
        swf.setFullParsing(false);
        swf.setEncoding(PropertyManager.defaultEncoding);

        // Copy frame rate and version
        swf.setFrameRate(file.getFrameRate());
        swf.setVersion(file.getVersion());
        swf.setFileSize(100);

        // Create the script
        Script scr = new Script(-1, 1);

        int depth = 0;
        int frame_no = 0;
        GifConverter gh = new GifConverter();
        for( int i = 0; i<images.length; ++i ) {
            GifTableBasedImage img = images[i];
            GifPalette palette = gif_image.getPaletteFor(img);
            GifGraphicControlExtension ctl_ext = img.controlExtension();

            // Create a LLBitmap for each table image
            LLBitmap bitmap = new LLBitmap();
            bitmap.setDimensions(img.width(), img.height());
            bitmap.setFormat(3); // GIF image are always 8 bits
            // but can have transparency
            bitmap.setAlpha((ctl_ext == null)? false: ctl_ext.hasTransparency());
            bitmap.setColorTableSize(palette.size() - 1);
            bitmap.setZLibData(GifConverter.getZlibData(palette, img));

            // Add the bitmap to the swf (FlashFile)
            swf.addDef(bitmap);

            // Draw shape with bitmap
            Shape shape = new Shape();
            // Set bitmap fill
            shape.setFillStyle0(0);
            shape.setFillStyle1(FillStyle.newClippedBitmap(bitmap));
            Rectangle2D rect = GeomHelper.newRectangle(img.left()*20
                                                       , img.top()*20
                                                       , img.width()*20
                                                       , img.height()*20);
            shape.drawRectangle(rect);
            shape.setBounds(rect);

            // This instance is what will be added to the movie
            Instance inst = new Instance();
            inst.def = shape;
            inst.matrix = null;

            // Remove the old bitmap(s) from the frame ?
            // TODO - This can depend on the disposal method, but
            if( frame_no>0 ) {
                Frame e_frame = scr.getFrameAt(frame_no);
                e_frame.removeInstance(depth);
                ++depth;
            }

            // Place the new bitmap on the frame
            Frame s_frame = scr.getFrameAt(frame_no);
            s_frame.addInstance(inst, depth);

            // work out the number of frames between images.
            int fcount = 1;
            if( ctl_ext != null ) {
                fcount = (ctl_ext.delayTime()*(file.getFrameRate() >> 8) + 99)/100;
                if( fcount<1 ) // min one frame
                    fcount = 1;
            }
            frame_no += fcount;
        }
        // Get the last frame (just in case the last image is displayed for more than
        // one frame.
        Frame s_frame = scr.getFrameAt(frame_no - 1);

        // Set the script to the swf (flash file)
        swf.setMainScript(scr);

        return swf;
    }

    /**
     * Reads an external media and adds it to this file (if it is not here yet)
     * and to media cache
     *
     * @param fileName name of the file to be added
     * @return FlashFile or Bitmap
     * @exception IVException
     */
    FlashFile addExternalMedia( FlashFile file, String file_name )
            throws IVException, IOException, GifException {
        // try to retrieve from the file's cache
        Object media = file.getExternalMedia(file_name);
        if( media != null && (media instanceof FlashFile) )
            return (FlashFile) media;

        // read the media
        IVUrl url = IVUrl.newUrl(file_name, file);
        InputStream is = url.getInputStream();
        FlashBuffer fb = new FlashBuffer(is);

        // detect media type
        FlashFile media_file = createSwfFromGif(file, file_name, fb);

        // add to this file's cache
        file.addExternalMedia(file_name, media_file);

        return media_file;
    }
}

;
