<%@ page contentType="application/x-shockwave-flash"
    import="com.iv.flash.api.*,com.iv.flash.api.text.*,com.iv.flash.util.*,com.iv.flash.log.*"
%>

<%!
    public void jspInit() {
        Util.init( "f:\\cvs\\jgen" );
        Log.setLogToFile( false );
    }
%>

<%

    String msg = request.getParameter( "MSG" );
    // create default flash file
    FlashFile file = FlashFile.newFlashFile();

    Script script = new Script(1);      // create main script with 1 frame
    script.setMain();
    file.setMainScript( script );       // set main script for the file

    Frame frame = script.newFrame();        // create new frame and add to the end of the timeline

    // load font from external font file
    Font font = FontDef.load( "AgencyGFB.fft", file );
    // create new text block
    Text text = Text.newText();
    // create new text run with 36 point height and red color
    TextItem item = new TextItem( msg, font, 36*20, AlphaColor.red );
    // add the item to the text block
    text.addTextItem( item );
    // set text block bounds in which text will be layed out
    text.setBounds( new Rect(0, 0, 100*20, 100*20) );

    // add instance of the text to the frame, to layer 1, with id matrix and color transform
    frame.addInstance(text, 1, new Matrix(), null);

    FlashOutput fob = file.generate();

    // Send back flash file
    ServletOutputStream sos = response.getOutputStream();
    sos.write( fob.getBuf(), 0, fob.getSize() );
    sos.close();
%>