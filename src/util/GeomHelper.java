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

import com.iv.flash.api.*;
import com.iv.flash.log.*;
import com.iv.flash.cache.*;
import com.iv.flash.url.*;

import java.awt.geom.Rectangle2D;
import java.awt.geom.AffineTransform;
import java.io.*;
import java.util.*;

/**
 * Geometric helper: AffineTransform, Rectangle and related stuff.
 *
 * @author Dmitry Skavish
 */
public class GeomHelper {

    /**
     * Creates new rectangle
     *
     * @return empty rectangle (everything zero)
     */
    public static Rectangle2D newRectangle() {
        return new java.awt.Rectangle();
    }

    /**
     * Creates new rectangle
     *
     * @param x      x coordinate
     * @param y      y coordinate
     * @param w      width of the rectangle
     * @param h      height of the rectangle
     * @return new rectangle
     */
    public static Rectangle2D newRectangle( int x, int y, int w, int h ) {
        return new java.awt.Rectangle(x,y,w,h);
    }

    /**
     * Creates new rectangle
     *
     * @param x      x coordinate
     * @param y      y coordinate
     * @param w      width of the rectangle
     * @param h      height of the rectangle
     * @return new rectangle
     */
    public static Rectangle2D newRectangle( double x, double y, double w, double h ) {
        return new java.awt.Rectangle((int)x,(int)y,(int)w,(int)h);
    }

    /**
     * Transforms specified rectangle and return its bounds
     *
     * @param m      matrix which is used to transform the rectangle
     * @param src    rectangle which is transformed
     * @param dst    destination rectangle which is used to hold the bounds
     * @return destination rectangle
     */
    public static Rectangle2D calcBounds( AffineTransform m, Rectangle2D src, Rectangle2D dst ) {
        double x0 = src.getMinX();
        double y0 = src.getMinY();
        double x1 = src.getMaxX();
        double y1 = src.getMaxY();
        double[] a = new double[] {
            x0, y0,     // left,    top
            x1, y1,     // right,   bottom
            x0, y1,     // left,    bottom
            x1, y0      // right,   top
        };
        m.transform( a, 0, a, 0, 4 );
        x0 = Math.min( Math.min(a[0],a[2]), Math.min(a[4],a[6]) );
        x1 = Math.max( Math.max(a[0],a[2]), Math.max(a[4],a[6]) );
        y0 = Math.min( Math.min(a[1],a[3]), Math.min(a[5],a[7]) );
        y1 = Math.max( Math.max(a[1],a[3]), Math.max(a[5],a[7]) );
        dst.setFrame( x0, y0, x1-x0, y1-y0 );
        return dst;
    }

    /**
     * Transforms specified rectangle and return its bounds
     *
     * @param m      matrix which is used to transform the rectangle
     * @param src    rectangle which is transformed
     * @return new rectangle which is used to hold the bounds
     */
    public static Rectangle2D calcBounds( AffineTransform m, Rectangle2D src ) {
        return calcBounds( m, src, newRectangle() );
    }

    /**
     * Adds one specified rectangle to another
     *
     * @param dst    destination rectangle
     * @param src    rectangle which is going to be added to destination one (can be null)
     * @return destination rectangle
     */
    public static Rectangle2D add( Rectangle2D dst, Rectangle2D src ) {
        if( src == null ) return dst;
        dst.add( src );
        return dst;
    }

    /**
     * Returns size of specified rectangle as if it were written to swf file
     *
     * @param r      specified rectangle
     * @return size of rectangle in bytes
     */
    public static int getSize( Rectangle2D r ) {
        int xmin = (int) r.getMinX();
        int xmax = (int) r.getMaxX();
        int ymin = (int) r.getMinY();
        int ymax = (int) r.getMaxY();

        int nBits = Util.getMinBitsS( Util.getMax(xmin,xmax,ymin,ymax) );
        int s = 5+nBits*4;
        return (s+7)/8;
    }

    /**
     * Concatenate two matrix without modifying them
     *
     * @param m1     left matrix
     * @param m2     right matrix
     * @return result of concatenation of two matrix (new matrix)
     */
    public static AffineTransform concatenate( AffineTransform m1, AffineTransform m2 ) {
        AffineTransform res = (AffineTransform) m1.clone();
        res.concatenate( m2 );
        return res;
    }

    private static final double c1 = 10000.0;

    /**
     * Discard 'scale' of the matrix
     * <p>
     * retrieve scale of the matrix and create new one which is descale
     * of the first and then multiply them in right order
     *
     * @param m      matrix to discard scale from, this matrix is modified
     * @return same matrix but scale is 1
     */
    public static AffineTransform deScaleMatrix( AffineTransform m ) {

        double scalex = 1.0;
        double scaley = 1.0;

        double[] r = new double[] { 0, c1, 0, 0, c1, 0 };

        m.transform( r, 0, r, 0, 3 );

        boolean mult = false;
        double sz = getDist( r, 0 );
        if( Math.abs(sz-c1) > 1e-2 ) {
            scaley = c1/sz;
            mult = true;
        }
        sz = getDist( r, 2 );
        if( Math.abs(sz-c1) > 1e-2 ) {
            scalex = c1/sz;
            mult = true;
        }

        if( mult ) {
            m.scale( scalex, scaley );
        }
        return m;
    }

    /**
     * Discard 'rotate' of the matrix
     * <p>
     * retrieve scale and transform of the matrix and create new one from them
     *
     * @param m      matrix to discard rotate from, this matrix is modified
     * @return same matrix but without rotate
     */
    public static AffineTransform deRotateMatrix( AffineTransform m ) {
        if( m.getShearX() == 0.0 && m.getShearY() == 0.0 ) return m;

        double scalex = 1.0;
        double scaley = 1.0;

        double[] r = new double[] { 0, c1, 0, 0, c1, 0 };

        m.transform( r, 0, r, 0, 3 );

        double sz = getDist( r, 0 );
        if( Math.abs(sz-c1) > 1e-2 ) {
            scaley = sz/c1;
        }
        sz = getDist( r, 2 );
        if( Math.abs(sz-c1) > 1e-2 ) {
            scalex = sz/c1;
        }

        m.setTransform( scalex, 0, 0, scaley, m.getTranslateX(), m.getTranslateY() );
        return m;
    }

    /**
     * Return distance between two points defined by the Rect
     *
     * @param r      rectangle which defines two points
     * @return distance
     */
    public static double getDist( Rectangle2D r ) {
        double dx = r.getWidth();
        double dy = r.getHeight();
        return Math.sqrt( dx*dx + dy*dy );
    }

    /**
     * Return distance between two points defined by array
     *
     * @param r      4 elements array which hold the points (x0,y0), (x1,y1)
     * @return distance between two points
     */
    public static double getDist( double[] r ) {
        return getDist( r, 0 );
    }

    /**
     * Return distance between two points defined by array
     *
     * @param r      array which hold the points (x0,y0), (x1,y1)
     * @param offset offset in the array
     * @return distance between two points
     */
    public static double getDist( double[] r, int offset ) {
        double dx = r[offset+2]-r[offset+0];
        double dy = r[offset+3]-r[offset+1];
        return Math.sqrt( dx*dx + dy*dy );
    }

    /**
     * Transforms specified rect using specified matrix and
     * returns rectangle which has width and height as of transformed one.
     *
     * @param m      specified matrix
     * @param r      specified rectangle
     * @return rectangle which has width and height as of transformed one.
     */
    public static Rectangle2D getTransformedSize( AffineTransform m, Rectangle2D r ) {
        double[] a = new double[] { 0, r.getHeight(), 0, 0, r.getWidth(), 0 };

        m.transform( a, 0, a, 0, 3 );

        return newRectangle( 0, 0, getDist(a,2), getDist(a,0) );
    }
}

