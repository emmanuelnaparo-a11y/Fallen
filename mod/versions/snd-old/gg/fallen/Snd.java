package gg.fallen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;

/** som de interface: a 1.21.11 trocou o nome de master para ui */
final class Snd {
 static PositionedSoundInstance of(SoundEvent s,float pitch,float volume){return PositionedSoundInstance.master(s,pitch,volume);}
}
