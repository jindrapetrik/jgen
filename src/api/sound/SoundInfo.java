package com.iv.flash.api.sound;

import com.iv.flash.api.*;
import com.iv.flash.parser.*;

/**
 * Sound with more API
 * FIXME: some refactoring needed here.
 *
 * @author James Taylor
 *
 */

public abstract class Sound extends LazySound {

    /** Create a new Instance of this sound */

    public Instance newInstance()
    {
        Instance inst = new Instance();

        inst.def = this;

        return inst;
    }
}
