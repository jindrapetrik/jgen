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

public final class Tokenizer {

    private String line;
    private int cur;
    private int length;
    private StringBuffer sb;

    public Tokenizer( String line ) {
        this.line = line;
        cur = 0;
        length = line.length();
        sb = new StringBuffer();
    }

    private boolean skipBlanks() {
        while( cur < length && line.charAt(cur) == ' ' ) cur++;
        return cur>=length;
    }

    public String getToken() {
        if( skipBlanks() ) return null;

        sb.setLength(0);
        boolean copy = false;
        boolean quotes;
        int start;

        char ch = line.charAt(cur);
        if( ch == '\"' ) {
            quotes = true;
            start = ++cur;
            if( cur>=length ) return null;
            ch = line.charAt(cur);
        } else {
            quotes = false;
            start = cur;
        }
        int end = cur;

mainLoop:
        for(;;) {
            switch( ch ) {
                case '\\':
                    if( !copy ) {
                        sb.append( line.substring(start,cur) );
                        copy = true;
                    }
                    cur++;
                    if( cur >= length ) break mainLoop;
                    ch = line.charAt(cur);
                    if( ch == 'n' ) sb.append('\n');
                    else if( ch == 'r' ) sb.append('\r');
                    else if( ch == '0' ) {
                        cur++;
                        if( cur >= length ) sb.append( 0 );
                        else {
                            if( line.charAt(cur) == 'x' || line.charAt(cur) == 'X' ) {
                                // hex
                                int code = 0;;
                                for( int l=++cur; cur<length && cur-l<4; cur++ ) {
                                    char c = line.charAt(cur);
                                    if( c >= '0' && c <= '9' ) {
                                        code = code<<4 + (c-'0');
                                    } else if( c >= 'a' && c <= 'f' ) {
                                        code = code<<4 + (c-'a'+10);
                                    } else if( c >= 'A' && c <= 'F' ) {
                                        code = code<<4 + (c-'A'+10);
                                    } else {
                                        cur--;
                                        break;
                                    }
                                }
                                sb.append( (char) code );
                            } else {
                                // oct
                                int code = 0;;
                                for( int l=++cur; cur<length && cur-l<6; cur++ ) {
                                    char c = line.charAt(cur);
                                    if( c >= '0' && c <= '7' ) {
                                        code = code<<3 + (c-'0');
                                    } else {
                                        cur--;
                                        break;
                                    }
                                }
                                sb.append( (char) code );
                            }
                        }
                    } else {
                        sb.append(ch);
                    }
                    break;
                case '\"':
                    if( quotes ) {
                        end = cur++;
                        if( skipBlanks() ) break mainLoop;
                        if( line.charAt(cur) == ',' ) cur++;
                        break mainLoop;
                    }
                    if( !copy ) sb.append(ch);
                    break;
                case ',':
                    if( !quotes ) {
                        end = cur++;
                        break mainLoop;
                    }
                    if( copy ) sb.append(ch);
                    break;
                default:
                    if( copy ) sb.append(ch);
                    break;
            }
            end = ++cur;
            if( cur>=length ) break;
            ch = line.charAt(cur);
        }

        String res;
        if( copy ) {
            res = new String(sb);
        } else {
            res = line.substring(start, end);
        }

        return res.trim();
    }

}
