package com.iv.flash;

import com.iv.flash.parser.*;
import com.iv.flash.util.*;
import com.iv.flash.url.*;
import com.iv.flash.api.*;

import com.iv.flash.api.sound.*;
import com.iv.flash.api.image.*;

import java.io.*;

/*
 * Test driver for asset wrapping ( MP3, GIF, JPEG )
 *
 */

public class AssetWrap {

	public static void main ( String args [] )
	{
		String inFilename;
		String outFilename;
		
		if ( args.length > 0 )	
		{
			inFilename = args[0];
		}
		else
		{
			System.out.println( "Error: No input file." );

			return;
		}

		if ( args.length > 1 )	
		{
			outFilename = args[1];
		}
		else
		{
			outFilename = inFilename + ".swf";
		}

		try
		{
			Script script = new Script(1);
			script.setMain();

			Frame frame = script.newFrame();
				
			frame.setName( "Asset" );

			if ( inFilename.endsWith( ".mp3" ) )
			{
       			Sound sound = MP3Sound.newMP3Sound( inFilename );
		
				SoundInfo soundInfo = SoundInfo.newSoundInfo( 0 );
				
				StartSound startSound = StartSound.newStartSound( sound, soundInfo );

				frame.addFlashObject( startSound );
			}

        	else if( inFilename.endsWith( ".gif" ) ) 
			{
				Bitmap bitmap;
				
	            bitmap = LLBitmap.newGIFBitmap( inFilename, true );
				
        		Instance inst = bitmap.newInstance( -1, -1, false, false );

				frame.addInstance( inst, 1 );
			}
			
			else if ( inFilename.endsWith( ".jpg" ) )
			{
				Bitmap bitmap;

	            bitmap = JPEGBitmap.newJPEGBitmap( inFilename, true );
				
		        Instance inst = bitmap.newInstance( -1, -1, false, false );

				frame.addInstance( inst, 1 );
        	}
        
			FlashFile file = FlashFile.newFlashFile();
			
			file.setMainScript( script );
			
			FlashOutputBuffer fob = file.generate();
				
			FileOutputStream out = new FileOutputStream( args[1] );
			
			out.write( fob.getBuf(), 0, fob.getPos() );
		}
		catch ( Exception e )
		{
			e.printStackTrace();
		}
	}
}
