package com.iv.flash.gif;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

interface GifIO
{
  void read(InputStream ins)
  throws IOException, GifException;

  void write(OutputStream outs)
  throws IOException, GifException;
};
