package com.iv.flash.gif;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

abstract class GifBlock
implements GifIO
{
  abstract int blockLabel();
  
  abstract public void read(InputStream ins)
  throws IOException, GifException;

  abstract public void write(OutputStream outs)
  throws IOException, GifException; 
};
