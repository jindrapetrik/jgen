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

package com.iv.flash.util;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.DataInputStream;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.util.zip.InflaterInputStream;
import java.util.zip.Deflater;
import java.util.zip.CRC32;
import java.util.Hashtable;
import com.iv.flash.parser.DataMarker;

/**
 * Helper class to decode PNG images.
 * Does not support interlaced images (yet :-)
 * Nor gAMA chunk (soon :-)
 * @author Patrick Talbot
 */
public class PNGHelper
{
	/** header chunk */
	private static final int CHUNK_IHDR = 0x49484452;
	/** palette chunk */
	private static final int CHUNK_PLTE = 0x504c5445;
	/** data chunk */
	private static final int CHUNK_IDAT = 0x49444154;
	/** end of file chunk */
	private static final int CHUNK_IEND = 0x49454e44;
	/** transparency chunk */
	private static final int CHUNK_tRNS = 0x74524e53;

	/** background (ignored) chunk */
	private static final int CHUNK_bKGD = 0x624b4744;
	/** chromaticities (ignored) chunk */
	private static final int CHUNK_cHRM = 0x6348524d;
	/** fractal image parameters (ignored) chunk */
	private static final int CHUNK_fRAc = 0x66524163;
	/** gamma (ignored) chunk */
	private static final int CHUNK_gAMA = 0x67414d41;
	/** GIF graphic control (ignored) chunk */
	private static final int CHUNK_gIFg = 0x67494667;
	/** GIF plain text (ignored) chunk */
	private static final int CHUNK_gIFt = 0x67494674;
	/** GIF application (ignored) chunk */
	private static final int CHUNK_gIFx = 0x67494678;
	/** histogram (ignored) chunk */
	private static final int CHUNK_hIST = 0x68495354;
	/** embedded ICC profile (ignored) chunk */
	private static final int CHUNK_iCCP = 0x69434350;
	/** unicode UTF-8 text (ignored) chunk */
	private static final int CHUNK_iTXt = 0x69545874;
	/** image offset (ignored) chunk */
	private static final int CHUNK_oFFs = 0x6f464673;
	/** calibration (ignored) chunk */
	private static final int CHUNK_pCAL = 0x7043414c;
	/** physical pixel dimension (ignored) chunk */
	private static final int CHUNK_pHYs = 0x70485973;
	/** significant bits (ignored) chunk */
	private static final int CHUNK_sBIT = 0x73424954;
	/** physical scale (ignored) chunk */
	private static final int CHUNK_sCAL = 0x7343414c;
	/** suggested palette (ignored) chunk */
	private static final int CHUNK_sPLT = 0x73504c54;
	/** standard RGB colour space (ignored) chunk */
	private static final int CHUNK_sRGB = 0x73524742;
	/** normal text (ignored) chunk */
	private static final int CHUNK_tEXt = 0x74455874;
	/** time stamp (ignored) chunk */
	private static final int CHUNK_tIME = 0x74494d45;
	/** compressed text (ignored) chunk */
	private static final int CHUNK_zTXt = 0x7a545874;

	/** PNG Signature */
	private static final int[] PNG_SIGN = { 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a };

	/** a flag to test if the header chunk has been encountered */
	private boolean	flagIHDR				= false;
	/** a flag to test if data chunks have been encountered */
	private boolean	flagIDAT				= false;
	/** a flag to test if the palette chunk has been encountered */
	private boolean	flagPLTE				= false;

	/** flag used to indicate that further computing is need to manage transparency */
	private boolean	tRNSPassRequired		= false;
	/** transparency color for colorType 0 and 2 */
	private RGB		tRNSKeyColor			= null;
	/** used to determine if transparency chunk exists */
	private boolean  flagtRNS				= false;

	/** number of bytes used per pixel */
	private int		colorType_components= -1;

	/** compression method should always be 0 = deflate/inflate, */
	private int		compressionMethod	= -1;
	/** filter method can be
	* 0 = none
	* 1 = sub
	* 2 = up
	* 3 = average
	* 4 = paeth
	*/
	private int		filterMethod		= -1;
	/** interlace method can be
	* 0 = not interlace
	* 1 = Adam7 interlacing
	*/
	private int		interlaceMethod		= -1;

	/** width of image*/
	private int		width				= -1;
	/** height of image */
	private int		height				= -1;
	/** pixels bit depth can be 1,2,4,8,16 */
	private int		bitDepth			= -1;

	/** color type can be
	* 0 = gray
	* 2 = RGB
	* 3 = paletted
	* 4 = gray + alpha
	* 6 = RGB + alpha
	*/
	private int		colorType			= -1;

	/** flag set if palette is used */
	private boolean	colorType_hasPalette= false;
	/** flag set if alpha channel exists for colorType = 4 or 6 */
	private boolean	colorType_hasAlpha	= false;
	/** flag set if not gray */
	private boolean	colorType_hasColor	= false;

	/** RGB Palette */
	private RGB[] 	palette;

	/** size of the palette */
	private int		colorsUsed = 0;

	/** main IDAT buffer */
	private byte[] 	buffer;

	/** Stream to read data from */
	private CRCInputStream source;

		/**
		 * A private input stream class used to read multi-byte integer values
		 * while maintaining CRC code for read bytes.
		 * Provides utility methods to read multi-byte integer values
		 * in both little- and bit-endian orders.
		 */
		//private
		public class CRCInputStream extends DataInputStream
		{
			/** crc checker */
			private CRC32 crc = new CRC32();

			/**
			* Constructor
			* @param inputStream java.io.InputStream
			*/
			public CRCInputStream(InputStream inputStream)
			{
				super(inputStream);
			}

			/**
			* Return the crc value
			* @return long
			*/
			public long getCRC()
			{
				return crc.getValue();
			}

			/**
			* Reset the crc checker
			*/
			public void reset()
			{
				crc.reset();
			}

			/**
			* Read one int and ensure the crc is updated
			* @return int
			*/
			public int read() throws IOException
			{
				int x = super.read();
				crc.update(x);
				return x;
			}

			/**
			* Read two ints
			* @return int
			*/
			public int read2() throws IOException, EOFException
			{
				int a = read();
				int b = read();
				return a | b << 8;
			}

			/**
			* Read two ints in reverse order
			* @return int
			*/
			public int read2n() throws IOException, EOFException
			{
				int b = read();
				int a = read();
				return a | b << 8;
			}

			/**
			* Read a long in reverse order
			* @return long
			*/
			public long read4n() throws IOException, EOFException
			{
				long b = (long)read2n();
				long a = (long)read2n();
				return a | b << 16;
			}
		}


		/**
		 * Private wrapper class for colors in RGBA float format
		 * Provides utilities to set Color from different input format
		 * And utilities to retrive them accordingly
		 */
		//private
		public class RGB
		{
			/** represents 15 bits format */
			private static final int FORMAT_RGB5 = 0x8050;
			/** represents 24 bits format */
			private static final int FORMAT_RGB8 = 0x8051;
			/** represents 16 bits format */
			private static final int FORMAT_RGB5_A1 = 0x8057;
			/** represents 32 bits format */
			private static final int FORMAT_RGBA8 = 0x8058;

			/** used to define color without alpha information */
			private static final int NO_ALPHA = -1;

			/** default alpha value */
			private static final float 	DEFAULT_ALPHA	= 1.0f;
			/** used to define color with default format */
			private static final float	DEFAULT_FORMAT	= 255.0f;

			/** red value */
			private float	red;
			/** green value */
			private float	green;
			/** blue value */
			private float	blue;
			/** alpha value */
			private float	alpha;

			/**
			* float gray constructor
			* @param gray float
			*/
			public RGB(float gray)
			{
				set(gray, gray, gray, DEFAULT_ALPHA);
			}

			/**
			* int gray constructor
			* @param gray int
			*/
			public RGB(int gray)
			{
				set(gray, gray, gray, NO_ALPHA, NO_ALPHA);
			}

			/**
			* int gray + alpha constructor
			* @param gray int
			* @param a int
			*/
			public RGB(int gray, int a)
			{
				set(gray, gray, gray, a, DEFAULT_FORMAT);
			}

			/**
			* float gray + alpha constructor
			* @param gray float
			* @param a float
			*/
			public RGB(float gray, float a)
			{
				set(gray, gray, gray, a);
			}

			/**
			* float r,g,b constructor
			* @param r float
			* @param g float
			* @param b float
			*/
			public RGB(float r, float g, float b)
			{
				set(r, g, b, DEFAULT_ALPHA);
			}

			/**
			* int r,g,b constructor
			* @param r int
			* @param g int
			* @param b int
			*/
			public RGB(int r, int g, int b)
			{
				set(r, g, b, NO_ALPHA, NO_ALPHA);
			}

			/**
			* int r,g,b + alpha constructor
			* @param r int
			* @param g int
			* @param b int
			* @param a int
			*/
			public RGB(int r, int g, int b, int a)
			{
				set((float)r / DEFAULT_FORMAT, (float)g / DEFAULT_FORMAT, (float)b / DEFAULT_FORMAT, (float) a/ DEFAULT_FORMAT);
			}

			/**
			* float r,g,b + alpha constructor
			* @param r float
			* @param g float
			* @param b float
			* @param a float
			*/
			public RGB(float r, float g, float b, float a)
			{
				set(r, g, b, a);
			}

			/**
			* general float r,g,b + alpha setter
			* @param r float
			* @param g float
			* @param b float
			* @param a float
			*/
			public void set(float r, float g, float b, float a)
			{
				red = r > 1.0f ? 1.0f : (r < 0.0f ? 0.0f : r);
				green = g > 1.0f ? 1.0f : (g < 0.0f ? 0.0f : g);
				blue = b > 1.0f ? 1.0f : (b < 0.0f ? 0.0f : b);
				alpha = a > 1.0f ? 1.0f : (a < 0.0f ? 0.0f : a);
			}

			/**
			* general int r,g,b + alpha setter
			* @param r int
			* @param g int
			* @param b int
			* @param a int
			* @param format float
			*/
			public void set(int r, int g, int b, int a, float format)
			{
				set((float)r / DEFAULT_FORMAT, (float)g / DEFAULT_FORMAT, (float)b / DEFAULT_FORMAT,
				format == NO_ALPHA ? DEFAULT_ALPHA : (float)a / format);
			}

			/**
			 * Return an int array of color packed in the requested format
			 * @param format int
			 * @return int[]
			 */
			public int[] getPacked(int format)
			{
				int r;
				int g;
				int b;
				switch(format)
				{
					case FORMAT_RGB5:
						r = (int)(red * 32.0f);
						g = (int)(green * 32.0f);
						b = (int)(blue * 32.0f);
						return new int[]
						{
							r + (g & 0x07) << 5,
							(g & 0x18) >> 3 + (b & 0x1f) << 2
						};
					case FORMAT_RGB8:
						return new int[]
						{
							(int)(red * 255.0f),
							(int)(green * 255.0f),
							(int)(blue * 255.0f)
						};
					case FORMAT_RGB5_A1:
						r = (int)(red * 32.0f);
						g = (int)(green * 32.0f);
						b = (int)(blue * 32.0f);
						return new int[]
						{
							r + (g & 0x07) << 5,
							(g & 0x18) >> 3 + (b & 0x1f) << 2 + (alpha > 0.5f ? 128 : 0)
						};
					case FORMAT_RGBA8:
						return new int[]
						{
							(int)(red * 255.0f),
							(int)(green * 255.0f),
							(int)(blue * 255.0f),
							(int)(alpha * 255.0f)
						};
					default:
						throw new IllegalArgumentException("Unknown color format "+format);
				}
			}

			/*
			* get the red value as a float
			* @return float
			*/
			public float getRed()
			{
				return red;
			}

			/*
			* get the green value as a float
			* @return float
			*/
			public float getGreen()
			{
				return green;
			}

			/*
			* get the blue value as a float
			* @return float
			*/
			public float getBlue()
			{
				return blue;
			}

			/*
			* get the alpha value as a float
			* @return float
			*/
			public float getAlpha()
			{
				return alpha;
			}

			/**
			* Set the alpha value as a float
			* @param alpha float
			*/
			public void setAlpha(float alpha)
			{
				this.alpha = alpha;
			}

			/*
			* Compare to RGB colors (with or without alpha)
			* @param rgb RGB the color to compare to
			* @param compareAlpha boolean (use or not alpha in the comparison)
			* @return boolean
			*/
			public boolean compareTo(RGB rgb, boolean compareAlpha)
			{
				if (rgb.getRed() == red && rgb.getGreen() == green && rgb.getBlue() == blue)
					if (!compareAlpha || (compareAlpha && rgb.getAlpha() == alpha))
						return true;
				return false;
			}
		}

	/*
	* Default constructor does nothing
	* You need to use the setInputStream method to set the input
	* before attempting to get the zlib buffer and info
	*/
	public PNGHelper()
	{ }

	/*
	* Constructor. Allocates a Buffered Input Stream to optimises reading
	* @param inputBuffer byte[]
	*/
	public PNGHelper(byte[] inputBuffer)
	{
		setInputBuffer(inputBuffer);
	}

	/*
	* Set the main inputStream and construct the CRCInputStream to read to
	* @param inputBuffer byte[]
	*/
	public void setInputBuffer(byte[] inputBuffer)
	{
		source = new CRCInputStream(new ByteArrayInputStream(inputBuffer));
	}

	/*
	* Return the width of the image
	* @return int
	*/
	public int getWidth()
	{
		return width;
	}

	/*
	* Return the height of the image
	* @return int
	*/
	public int getHeight()
	{
		return height;
	}

	/*
	* Return the palette size (= -1 if none)
	* @return int
	*/
	public int getColorTableSize()
	{
		return (colorsUsed -1);
	}

	/*
	* Return transparency
	* if colorType = 4 or 6, the image uses Alpha Channel
	* Otherwise if a tRNS chunk has been seen
	* @return boolean
	*/
	public boolean hasTransparency()
	{
		return (colorType>3 || flagtRNS);
	}

	/*
	* Return a color format compatible with Flash expectancy
	* 3 = 8 bits; 4 = 16 bits; 5 = 32 bits
	* Based on the colorType_components value
	* And the bitDepth of image
	* @return int
	*/
	public int getFormat()
	{
		int format;
		switch (colorType_components)
		{
			case 1:
				format = 3; // 8 bits
				if (colorType == 0)
					format = 5;
				if (bitDepth == 16)
					format = 5;
				break;
			//case 2:
				//format = 4; // 16 bits : forget about it
				//break;
			default:
				format = 5; // 32 bits
				break;
		}
		return format;
	}

	/*
	* Return the zLib compressed Image data.
	* We should be able to send back the IDAT buffer... unfortunately,
	* its format is not recognised as such by Flash Player !
	* So basically we need to compute our own zLib compression
	* on data compatible with Flash
	* This can be time consuming !
	* @return DataMarker the zlibDatas
	* @exception java.io.IOException
	* @exception java.io.EOFException
	*/
	public DataMarker getZlibData() throws IOException,EOFException,IVException
	{
		RGB[][] rgb = read();
		boolean transparency = hasTransparency();
		int format = getFormat();
		int mult = 1;
		switch (format)
		{
			case 4:
				mult = 2;
				break;
			case 5:
				mult = 4;
		}
		byte[] tempData;
		int plus = 3;
		int[] pixel;
		int idx = 0;
		int falsewidth = width;
		int added = 0;
		int maxpixels = width * height;
		// calculate padding (if needed)
		if ((mult == 1) && (width % 4 > 0))
		{
			while (falsewidth % 4 > 0)
			{
				falsewidth++;
				added++;
			}
			maxpixels = falsewidth * height;
		}

		if (colorType_hasPalette)
		{
			if (transparency) // Use RGBA palette
				plus++;

			tempData = new byte[(maxpixels) + (colorsUsed*plus)]; // Index + Palette RGB(A)
			for (int i = 0; i < colorsUsed; i++)
			{
				if (transparency)
					pixel = palette[i].getPacked(RGB.FORMAT_RGBA8);
				else
					pixel = palette[i].getPacked(RGB.FORMAT_RGB8);

				if (transparency && pixel[3] == 0x00) // the color itself should be 0
				{
					tempData[idx++] = 0;
					tempData[idx++] = 0;
					tempData[idx++] = 0;
				}
				else
				{
					tempData[idx++] = (byte) ((pixel[0]));
					tempData[idx++] = (byte) ((pixel[1]));
					tempData[idx++] = (byte) ((pixel[2]));
				}
				if (transparency)
					tempData[idx++] = (byte) ((pixel[3]));
			}
		}
		else
		{
			if (transparency)
				mult = 4;
			tempData = new byte[(maxpixels * mult)]; // RGB (+ Alpha)
		}

		for (int y = 0; y < height; y++)
		{
			for (int x = 0; x < width; x++)
			{
				if (colorType_hasPalette)
				{
					if (transparency)
						pixel = rgb[y][x].getPacked(RGB.FORMAT_RGBA8);
					else
						pixel = rgb[y][x].getPacked(RGB.FORMAT_RGB8);
					int b = 0;
					for (int i = 0; i < palette.length; i++)
					{
						if (palette[i].compareTo(rgb[y][x],false))
						{
							b = i;
							break;
						}
					}
					tempData[idx++] = (byte) b;
				}
				else
				{
					if (mult == 4)
						pixel = rgb[y][x].getPacked(RGB.FORMAT_RGBA8);
					else if (mult == 2)
						pixel = rgb[y][x].getPacked(RGB.FORMAT_RGB5_A1);
					else
						pixel = rgb[y][x].getPacked(RGB.FORMAT_RGB8);

					if (mult == 4)
						tempData[idx++] = (byte) ((pixel[3]));
					tempData[idx++] = (byte) ((pixel[0]));
					if (mult > 1)
						tempData[idx++] = (byte) ((pixel[1]));
					if (mult == 4)
						tempData[idx++] = (byte) ((pixel[2]));
				}
			}
			if (added > 0) // 32 bits padding for 8 bits image
			{
				for (int i = 0; i < added; i++)
				{
					tempData[idx++] = 0x00;
				}
			}
		}
		Deflater deflater = new Deflater(9); // MAXIMUM Compression
		deflater.setInput(tempData);
		byte[] data = new byte[(maxpixels * mult) + (colorsUsed*plus)];
		deflater.finish();
		int defsize = deflater.deflate(data);
		byte[] buff = new byte[defsize];
		System.arraycopy(data,0,buff,0,defsize);
		DataMarker zlibDatas = new DataMarker(buff,0,buff.length);
		return zlibDatas;
	}

	/***********************************************************************************
	**				 				PRIVATE IMPLEMENTATION							  **
	***********************************************************************************/

	/*
	* Reads the actual datas, return a multiDimentionnal RGB array : the pixels
	* @return RGB[][]
	* @exception java.io.IOException
	* @exception java.io.EOFException
	*/
	private RGB[][] read() throws IOException,EOFException,IVException
	{
		if (source == null)
			throw new IOException("Null input stream");
		source.mark(Integer.MAX_VALUE);
		buffer = new byte[0];
		try
		{
			for (int i = 0; i < 8; i++)
				if (source.read() != PNG_SIGN[i])
					throw new IOException("Not a valid PNG file");

			int length;
			int id;
			while(true)
			{
				length = (int)source.read4n();
				source.reset();
				id = (int)source.read4n();
				switch(id)
				{
					// Critical chunks
					case CHUNK_IHDR: readChunk_IHDR(length); break;
					case CHUNK_PLTE: readChunk_PLTE(length); break;
					case CHUNK_tRNS: readChunk_tRNS(length); break;
					case CHUNK_IDAT: readChunk_IDAT(length); break;
					case CHUNK_IEND:
						if (!flagIHDR || !flagIDAT)
							throw new IOException("No header or data chunk found");
						return decode(buffer);

					// known, ignored chunks
					case CHUNK_bKGD:
					case CHUNK_cHRM:
					case CHUNK_fRAc:
					case CHUNK_gAMA: // todo
					case CHUNK_gIFg:
					case CHUNK_gIFt:
					case CHUNK_gIFx:
					case CHUNK_hIST:
					case CHUNK_iCCP:
					case CHUNK_iTXt:
					case CHUNK_oFFs:
					case CHUNK_pCAL:
					case CHUNK_pHYs:
					case CHUNK_sBIT:
					case CHUNK_sCAL:
					case CHUNK_sPLT:
					case CHUNK_sRGB:
					case CHUNK_tEXt:
					case CHUNK_tIME:
					case CHUNK_zTXt:
						source.skipBytes(length + 4); // skip it and its CRC code
						break;
					default:
						// unknown chunk...
						if ( (id & 0x20000000) == 0)
							// if critical we throw...
							throw new IOException("Unknown critical chunk "+
								(char)((id >> 24) & 0xff) + (char)((id >> 16) & 0xff) +
								(char)((id >> 8) & 0xff) + (char)(id & 0xff));
							// otherwise, skip that chunk and its CRC code
							source.skipBytes(length + 4);
				}
			}
		}
		catch (EOFException eofe)
		{
			throw new EOFException("Reached unexpected EOF");
		}
		catch(IOException ioe)
		{
			throw new IOException("Error while reading file");
		}
	}

	/**
	* Deal with the transparency chunk
	* @param length int the length of the chunk to read
	* @exception java.io.IOException
	*/
	private void readChunk_tRNS(int length) throws IOException
	{
		if (!flagIHDR || flagIDAT)
			throw new IOException("Misplaced transparency chunk");

		switch(colorType)
		{
			case 0: // grayscale
				int tmp1 = source.read();
				int tmp2 = source.read();

				if (bitDepth < 16)
				{
					int max = 1;
					switch (bitDepth)
					{
						case 1:
							max = 256;
							break;
						case 2:
							max = 256/4;
							break;
						case 4:
							max = 256/16;
							break;
					}
					if (bitDepth == 1) // (0x00 or 0xff)
						tRNSKeyColor = new RGB(tmp2*max);
					else
					{
						tmp1 = ((tmp2 + 1) * max) - 1;
						tmp1 = (tmp1 < 0) ? 0 : tmp1;
						tRNSKeyColor = new RGB(tmp1);
					}
				}
				else
					tRNSKeyColor = new RGB((float)(tmp1 << 8 | tmp2) / 65535.0f);

				tRNSKeyColor.setAlpha(0.0f);
				tRNSPassRequired = true;
				break;
			case 2: // RGB
				int tmp;
				int cr1 = source.read();
				int cr2 = source.read();
				int cg1 = source.read();
				int cg2 = source.read();
				int cb1 = source.read();
				int cb2 = source.read();
				if (bitDepth < 16)
				{
					tRNSKeyColor = new RGB(cr2, cg2, cb2);
				}
				else
					tRNSKeyColor = new RGB((float)(cr1 << 8 | cr2) / 65535.0f,
						(float)(cg1 << 8 | cg2) / 65535.0f, (float)(cb1 << 8 | cb2) / 65535.0f);
				tRNSKeyColor.setAlpha(0.0f);
				tRNSPassRequired = true;
				break;
			case 3: // paletted
				// update palette entries with alpha information
				for (int i = 0; i < length; i++)
					palette[i].setAlpha((float)source.read() / 255.0f);
				break;
			default: // 4 and 6 colorType should not have tranparency chunk, they have Alpha channel instead
				throw new IOException("Unexpected transparency chunk");
		}
		flagtRNS = true;

		long okCRC = source.getCRC();
		if (source.read4n() != okCRC)
			throw new IOException("Invalid CRC for tRNS chunk " + length);
	}

	/**
	* Deal with the palette chunk
	* @param length int the length of the chunk to read
	* @exception java.io.IOException
	*/
	private void readChunk_PLTE(int length) throws IOException
	{
		if (!flagIHDR || flagIDAT)
			throw new IOException("Misplaced palette chunk");

		if (length % 3 != 0)
			throw new IOException("Invalid palette size: "+ length +" bytes");
		if (colorType != 3)
		{
			// throw new IOException("Palette must not appear in grayscale or RGB images");
			// eat the entries
			int tmp;
			for (int i = 0; i < length; i++)
				tmp = source.read();
		}
		else
		{
			flagPLTE = true;
			int entries = length / 3;
			colorsUsed = entries;
			palette = new RGB[entries];
			for (int i = 0; i < entries; i++)
				palette[i] = new RGB(source.read(), source.read(), source.read());
		}
		long okCRC = source.getCRC();
		if (source.read4n() != okCRC)
				throw new IOException("Invalid CRC for PLTE chunk");
	}

	/**
	* Deal with the header chunk
	* @param length int the length of the chunk to read
	* @exception java.io.IOException
	*/
	private void readChunk_IHDR(int length) throws IOException,IVException
	{
		if (flagIHDR)
			throw new IOException("Duplicate header chunks");
		flagIHDR = true;

		width = (int)source.read4n();
		height = (int)source.read4n();
		bitDepth = source.read();
		colorType = source.read();
		compressionMethod = source.read();
		filterMethod = source.read();
		interlaceMethod = source.read();

		if ( (width == 0) || (height == 0) )
			throw new IOException("Invalid image size: "+width+"x"+height);
		switch(colorType)
		{
			case 0: // grayscale: 1, 2, 4, 8, 16
				if ( (bitDepth != 1) && (bitDepth != 2) && (bitDepth != 4) &&
					(bitDepth != 8) && (bitDepth != 16) )
					throw new IOException
						("Invalid bit depth: "+ bitDepth +" for color type: grayscale");
				colorType_components = 1;
				//colorType_hasPalette = false;
				//colorType_hasColor = false;
				//colorType_hasAlpha = false;
				break;
			case 3: // paletted: 1, 2, 4, 8
				if ( (bitDepth != 1) && (bitDepth != 2) && (bitDepth != 4) && (bitDepth != 8) )
					throw new IOException
						("Invalid bit depth: "+ bitDepth +" for color type: paletted");
				colorType_components = 1;
				colorType_hasPalette = true;
				colorType_hasColor = true;
				//colorType_hasAlpha = false;
				break;
			case 2: // RGB: 8, 16
				if ( (bitDepth != 8) && (bitDepth != 16) )
					throw new IOException
						("Invalid bit depth: "+ bitDepth +" for color type: RGB");
				colorType_components = 3;
				//colorType_hasPalette = false;
				colorType_hasColor = true;
				//colorType_hasAlpha = false;
				break;
			case 4: // gray + alpha: 8, 16
				if ( (bitDepth != 8) && (bitDepth != 16) )
					throw new IOException
						("Invalid bit depth: "+ bitDepth +" for color type: gray + alpha");
				colorType_components = 2;
				//colorType_hasPalette = false;
				//colorType_hasColor = false;
				colorType_hasAlpha = true;
				break;
			case 6: // RGB + alpha: 8, 16
				if ( (bitDepth != 8) && (bitDepth != 16) )
					throw new IOException
						("Invalid bit depth: "+ bitDepth +" for color type: RGB + alpha");
				colorType_components = 4;
				//colorType_hasPalette = false;
				colorType_hasColor = true;
				colorType_hasAlpha = true;
				break;
			default:
				throw new IOException("Invalid color type: "+ colorType);
		}
		if (compressionMethod != 0)
			throw new IOException
				("Unsupported compression method: "+ compressionMethod);
		if (filterMethod != 0)
			throw new IOException("Unsupported filter method: "+ compressionMethod);
		if ( (interlaceMethod != 0) && (interlaceMethod != 1) )
			throw new IOException("Unsupported interlace method: "+ interlaceMethod);
		if (interlaceMethod != 0)
			throw new IVException( "pngInterNotSup" );
			//throw new IOException("Interlace method not yet implemented");

		long okCRC = source.getCRC();
		if (source.read4n() != okCRC)
			throw new IOException("Invalid CRC for IHDR chunk");
	}

	/**
	* Deal with data chunks
	* @param length int the length of the chunk to read
	* @exception java.io.IOException
	*/
	private void readChunk_IDAT(int length) throws IOException
	{
		if (!flagIHDR)
			throw new IOException("Data chunks before header");
		if ( (colorType == 3) && (!flagPLTE) )
			throw new IOException("Missing palette");
		flagIDAT = true;

		int oldLength = buffer.length;
		int newLength = oldLength + length;
		byte[] zlibNew = new byte[newLength];
		System.arraycopy(buffer, 0, zlibNew, 0, oldLength);

		for (int i = oldLength; i < newLength; i++)
			zlibNew[i] = (byte)source.read();

		buffer = zlibNew;

		long okCRC = source.getCRC();
		if (source.read4n() != okCRC)
			throw new IOException("Invalid CRC for IDAT chunk");
	}

	/*
	* Decodes the zLib buffer according to compression/filtering
	* and return an array of pixel computed based on the colorType/bitDepth
	* need to take interlaced method (Adam7) into account
	* @param zlibStream byte[]
	* @return RGB[][]
	* @exception java.io.IOException
	*/
	private RGB[][] decode(byte[] zlibStream) throws IOException
	{
		InflaterInputStream inflater = new InflaterInputStream(
					new java.io.ByteArrayInputStream(zlibStream));

		int bytesPerScanline = (int)( (float)width *
									(float)bitDepth *
									(float)colorType_components / 8.0f );
		if (colorType==3)
		{
			// width/bitdepth
			switch (bitDepth)
			{
				case 1:
					if ((width%8)>0)
						bytesPerScanline++;
						break;
				case 2:
					if ((width%4)>0)
						bytesPerScanline++;
					break;
				case 4:
					if ((width%2)>0)
						bytesPerScanline++;
					break;
			}
		}
		int[][] scanlines = new int[height][bytesPerScanline];
		int[]	filters	= new int[height];

		// decompressing
		if (interlaceMethod == 0)
		{
			for (int y = 0; y < height; y++)
			{
				filters[y] = inflater.read();
				for (int x = 0; x < bytesPerScanline; x++)
					scanlines[y][x] = inflater.read();
			}
		}
		else
		{
			// deinterlacing and decompressing should occur at the same time
			// because we are reading a filter int per scanline
			// for now, since we don't allow interlaced png...
			// we are doing the same
			for (int y = 0; y < height; y++)
			{
				filters[y] = inflater.read();
				for (int x = 0; x < bytesPerScanline; x++)
					scanlines[y][x] = inflater.read();
			}
		}

		// filtering
		int bytesPerPixel = bitDepth * colorType_components / 8;
		bytesPerPixel = bytesPerPixel == 0 ? 1 : bytesPerPixel;

		int a, b, c, pa, pb, pc, p; // for paeth filter
		for (int y = 0; y < height; y++)
		{
			switch(filters[y])
			{
				case 0:
					// no filtering
					break;
				case 1: // sub

					for (int x = bytesPerPixel; x < bytesPerScanline; x++)
						scanlines[y][x] = (scanlines[y][x] + scanlines[y][x - bytesPerPixel])
											& 0xff;
					break;
				case 2: // up
					if (y == 0)
						break;
					for (int x = 0; x < bytesPerScanline; x++)
						scanlines[y][x] = (scanlines[y][x] + scanlines[y - 1][x]) & 0xff;
					break;
				case 3: // average
					if (y != 0)
						for (int x = 0; x < bytesPerPixel; x++)
							scanlines[y][x] = (scanlines[y][x] + (scanlines[y - 1][x] / 2) )
							& 0xff;
					for (int x = bytesPerPixel; x < bytesPerScanline; x++)
						scanlines[y][x] = (scanlines[y][x] +
							(scanlines[y][x - bytesPerPixel] + (y == 0 ? 0 : scanlines[y - 1][x]) )
							/ 2) & 0xff;
					break;
				case 4: // paeth
					int x = 0;
					if (y == 0)
					{
						for (; x < bytesPerPixel; x++)
					 		scanlines[y][x] = 0xff & scanlines[y][x];
					 	for (; x < bytesPerScanline; x++)
						{
							p = scanlines[y][x - bytesPerPixel];
							scanlines[y][x] = 0xff & (p + scanlines[y][x]);
				 		}
					}
					else
					{
						for (; x < bytesPerPixel; x++)
							scanlines[y][x] = 0xff & (scanlines[y - 1][x] + scanlines[y][x]);

						for (; x < bytesPerScanline; x++)
						{
							a = scanlines[y][x - bytesPerPixel]; 		// left
							b = scanlines[y - 1][x];					// above
							c = scanlines[y - 1][x - bytesPerPixel];	// upper left

							// Paeth tests
							p = (a + b) - c; // initial estimate
							pa = p > a ? p - a : a - p; // nearest distance to a
							pb = p > b ? p - b : b - p; // nearest distance to b
							pc = p > c ? p - c : c - p; // nearest distance to c

							if ((pa <= pb) && (pa <= pc))
								p = a;
							else if (pb <= pc)
								p = b;
							else
								p = c;
							scanlines[y][x] = 0xff & (p + scanlines[y][x]);
						}
					}
					break;
				default:
					// nothing
					break;
			}
		}

		// decoding byte values to pixel values
		RGB[][] rgb		= new RGB[height][width];
		int bb; // temp
		int cr, cg, cb, ca;
		switch(colorType)
		{

			case 0: // grayscale: 1, 2, 4, 8, 16
				switch(bitDepth)
				{
					case 1:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width;)
							{
								b = scanlines[y][scanX++];
								for (int z = 7; ((x < width) && (z > -1)) ; z--)
								{
									bb = ((b >> z) & 0x01) * 256;
									RGB color = new RGB(bb, bb, bb);
									if (tRNSPassRequired) // Apply transparency
									{
										if (color.compareTo(tRNSKeyColor,false)) // on the right color
										{
											color = new RGB(0);
											color.setAlpha(0.0f);
										}
									}
									rgb[y][x++] = color;
								}
							}
						}
						break;
					case 2:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width;)
							{
								b = scanlines[y][scanX++];
								for (int z = 6; ((x < width) && (z > -1)) ; z -= 2)
								{
									bb = ((((b >> z) & 0x03) + 1) * 64) - 1;
									bb = (bb < 0) ? 0 : bb;
									RGB color = new RGB(bb, bb, bb);
									if (tRNSPassRequired) // Apply transparency
									{
										if (color.compareTo(tRNSKeyColor,false)) // on the right color
										{
											color = new RGB(0);
											color.setAlpha(0.0f);
										}
									}
									rgb[y][x++] = color;
								}
							}
						}
						break;
					case 4:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width;)
							{
								b = scanlines[y][scanX++];
								bb = ((((b >> 4) & 0x0f) + 1) * 16) - 1;
								bb = (bb < 0) ? 0 : bb;
								RGB color = new RGB(bb, bb, bb);
								if (tRNSPassRequired) // Apply transparency
								{
									if (color.compareTo(tRNSKeyColor,false)) // on the right color
									{
										color = new RGB(0);
										color.setAlpha(0.0f);
									}
								}
								rgb[y][x++] = color;
								if (x < width)
								{
									bb = ((( b       & 0x0f) + 1) * 16) -1;
									bb = (bb < 0) ? 0 : bb;
									color = new RGB(bb, bb, bb);
									if (tRNSPassRequired) // Apply transparency
									{
										if (color.compareTo(tRNSKeyColor,false)) // on the right color
										{
											color = new RGB(0);
											color.setAlpha(0.0f);
										}
									}
									rgb[y][x++] = color;
								}
							}
						}
						break;
					case 8:
						for (int y = 0; y < height; y++)
						{
							for (int x = 0; x < width; x++)
							{
								RGB color = new RGB(scanlines[y][x]);
								if (tRNSPassRequired) // Apply transparency
								{
									if (color.compareTo(tRNSKeyColor,false)) // on the right color
									{
										color = new RGB(0);
										color.setAlpha(0.0f);
									}
								}
								rgb[y][x] = color;
							}
						}
						break;
					case 16:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width; x++)
							{
								RGB color = new RGB ((float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f);
								if (tRNSPassRequired) // Apply transparency
								{
									if (color.compareTo(tRNSKeyColor,false)) // on the right color
									{
										color = new RGB(0);
										color.setAlpha(0.0f);
									}
								}
								rgb[y][x] = color;
							}
						}
						break;
				}
				break;

			case 2: // RGB: 8, 16
				switch(bitDepth)
				{
					case 8:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width; x++)
							{
								RGB color = new RGB(scanlines[y][scanX++],
													scanlines[y][scanX++],
													scanlines[y][scanX++]);
								if (tRNSPassRequired) // Apply transparency
								{
									if (color.compareTo(tRNSKeyColor,false)) // on the right color
									{
										color = new RGB(0);
										color.setAlpha(0.0f);
									}
								}
								rgb[y][x] = color;
							}
						}
						break;
					case 16:
						// this one is really weird, further tests will be required
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width; x++)
							{
								float aa = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;
								float ab = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;
								float ac = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;
								RGB color = new RGB(aa, ab, ac);

								if (tRNSPassRequired) // Apply transparency
								{
									if (color.compareTo(tRNSKeyColor,false)) // on the right color
									{
										color = new RGB(0);
										color.setAlpha(0.0f);
									}
								}
								rgb[x][y] = color;
							}
						}
						break;
				}
				break;
			case 3: // paletted: 1, 2, 4, 8
				switch(bitDepth)
				{
					case 1:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width;)
							{
								if (scanX < bytesPerScanline)
								{
									b = scanlines[y][scanX++];
									for (int z = 7; ((x < width) && (z > -1)) ; z--)
									{
										bb = (b >> z) & 0x01;
										rgb[y][x++] = palette[bb];
									}
								}
								else
									break;
							}
						}
						break;
					case 2:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width;)
							{
								if (scanX < bytesPerScanline)
								{
									b = scanlines[y][scanX++];
									for (int z = 6; ((x < width) && (z > -1)) ; z -= 2)
									{
										bb = (b >> z) & 0x03;
										rgb[y][x++] = palette[bb];
									}
								}
								else
									break;
							}
						}
						break;
					case 4:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width;)
							{
								if (scanX <= bytesPerScanline)
								{
									b = scanlines[y][scanX++];
									bb = (b >> 4) & 0x0f; rgb[y][x++] = palette[bb];
									if (x < width)
									{
										bb =  b       & 0x0f;
										rgb[y][x++] = palette[bb];
									}
								}
								else
									break;
							}
						}
						break;
					case 8:
						for (int y = 0; y < height; y++)
						{
							for (int x = 0; x < width; x++)
								rgb[y][x] = palette[scanlines[y][x]];
						}
						break;
				}
				break;
			case 4: // gray + alpha: 8, 16
				switch(bitDepth)
				{
					case 8:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width; x++)
							{
								// cr used as 'gray'
								cr = scanlines[y][scanX++];
								ca = scanlines[y][scanX++];

								// apply alpha
								cr -= (255 - ca);

								rgb[y][x] = new RGB(cr, ca);
							}
						}
						break;
					case 16:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width; x++)
							{
								// aa used as 'gray'
								float aa = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;
								float ab = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;

								// apply alpha
								aa -= (1.0f - ab);

								rgb[y][x] = new RGB(aa, ab);
							}
						}
						break;
				}
				break;
			case 6: // RGB + alpha: 8, 16
				switch(bitDepth)
				{
					case 8:
						int idx = 0;
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width; x++)
							{
								cr = scanlines[y][scanX++];
								cg = scanlines[y][scanX++];
								cb = scanlines[y][scanX++];
								ca = scanlines[y][scanX++];

								// apply alpha
								cr -= (255 - ca);
								cg -= (255 - ca);
								cb -= (255 - ca);

								rgb[y][x] = new RGB(cr, cg, cb, ca);
							}
						}
						break;
					case 16:
						for (int y = 0; y < height; y++)
						{
							int scanX = 0;
							for (int x = 0; x < width; x++)
							{
								float aa = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;
								float ab = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;
								float ac = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;
								float ad = (float)(scanlines[y][scanX++] << 8 |
													scanlines[y][scanX++]) / 65535.0f;

								// apply alpha
								aa -= (1.0f - ad);
								ab -= (1.0f - ad);
								ac -= (1.0f - ad);

								rgb[y][x] = new RGB(aa, ab, ac, ad);
							}
						}
						break;
				}
		}

		return rgb;
	}

}
