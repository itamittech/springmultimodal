import { AbsoluteFill, staticFile, useCurrentFrame, useVideoConfig, spring, interpolate, Audio, Sequence } from 'remotion';
import React, { useEffect, useState } from 'react';
import { continueRender, delayRender } from 'remotion';
import { Character } from './Character';

// Interface for our story data
interface StoryData {
    title: string;
    story: string;
    funFact: string;
}

export const StoryComposition: React.FC = () => {
    const [handle] = useState(() => delayRender());
    const [data, setData] = useState<StoryData | null>(null);
    const frame = useCurrentFrame();
    const { fps, height, width } = useVideoConfig();

    // Fetch the story data from the public folder
    useEffect(() => {
        fetch(staticFile('story.json'))
            .then((res) => res.json())
            .then((json) => {
                setData(json);
                continueRender(handle);
            })
            .catch((err) => {
                console.error("Error loading story.json", err);
                setData({
                    title: "Waiting for Story...",
                    story: "Go to the Food Explorer app and generate a story to see it appear here!",
                    funFact: "Did you know this video updates automatically?"
                });
                continueRender(handle);
            });
    }, [handle]);

    if (!data) {
        return null;
    }

    // --- Animations ---

    // Rotating Background Gradient
    const bgRotation = frame / 2;

    // Character Entry (Bounce in)
    const charScale = spring({
        frame: frame - 15,
        fps,
        config: { damping: 12 }
    });

    // Image Entry (Spin & Scale)
    const imageScale = spring({
        frame: frame - 45,
        fps,
        config: { damping: 10 }
    });

    // Text Reveal (Typewriter effect simulation via opacity)
    const textOpacity = interpolate(frame, [60, 90], [0, 1]);

    return (
        <AbsoluteFill style={{
            background: `linear-gradient(${bgRotation}deg, #FF9A9E 0%, #FECFEF 99%, #FECFEF 100%)`,
            fontFamily: 'Fredoka, sans-serif', // Assuming font is available or fallback
            overflow: 'hidden',
            color: '#2c3e50'
        }}>
            {/* @ts-ignore */}
            <Audio src={staticFile('story-audio.mp3')} />

            {/* Background Particles (Simple Circles) */}
            {[...Array(10)].map((_, i) => (
                <div key={i} style={{
                    position: 'absolute',
                    top: `${(i * 137) % 100}%`,
                    left: `${(i * 263) % 100}%`,
                    width: 20 + (i % 5) * 10,
                    height: 20 + (i % 5) * 10,
                    borderRadius: '50%',
                    background: 'rgba(255,255,255,0.4)',
                    transform: `translateY(${-frame * (0.5 + i * 0.1)}px)`
                }} />
            ))}

            {/* Header Title */}
            <div style={{
                position: 'absolute',
                top: 80,
                width: '100%',
                textAlign: 'center',
                zIndex: 10
            }}>
                <h1 style={{
                    fontSize: 70,
                    color: '#FFF',
                    textShadow: '0 4px 0 rgba(0,0,0,0.1)',
                    margin: 0,
                    transform: `scale(${spring({ frame, fps })}`
                }}>
                    {data.title}
                </h1>
            </div>

            {/* Content Container */}
            <div style={{
                position: 'absolute',
                top: 250,
                bottom: 250,
                left: 50,
                right: 50,
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'center',
                alignItems: 'center',
                gap: 50
            }}>
                {/* Food Image Circle */}
                <div style={{
                    width: 500,
                    height: 500,
                    borderRadius: '50%',
                    border: '15px solid white',
                    boxShadow: '0 20px 40px rgba(0,0,0,0.15)',
                    overflow: 'hidden',
                    transform: `scale(${Math.max(0, imageScale)}) rotate(${interpolate(frame, [45, 100], [-10, 0], { extrapolateRight: 'clamp' })}deg)`,
                    zIndex: 2
                }}>
                    <img
                        src={staticFile('input-image.jpg')}
                        onError={(e) => { (e.target as HTMLImageElement).src = "https://via.placeholder.com/500?text=Food"; }}
                        style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                    />
                </div>

                {/* Character Narrator */}
                <div style={{
                    position: 'absolute',
                    bottom: -50,
                    left: -20,
                    transform: `scale(${Math.max(0, charScale)})`,
                    zIndex: 3
                }}>
                    <Character />
                </div>

                {/* Story Box (Speech Bubble Style) */}
                <div style={{
                    background: 'white',
                    padding: 50,
                    borderRadius: 40,
                    borderBottomLeftRadius: 0, // Speech bubble tail effect
                    boxShadow: '0 10px 30px rgba(0,0,0,0.1)',
                    opacity: textOpacity,
                    maxWidth: 800,
                    zIndex: 1,
                    marginLeft: 150 // Make room for character
                }}>
                    <p style={{
                        fontSize: 38,
                        lineHeight: 1.5,
                        margin: 0,
                        fontWeight: 600
                    }}>
                        {data.story}
                    </p>
                </div>
            </div>

            {/* Fun Fact Footer */}
            <div style={{
                position: 'absolute',
                bottom: 50,
                left: 50,
                right: 50,
                background: '#4ECDC4',
                padding: 30,
                borderRadius: 20,
                color: 'white',
                transform: `translateY(${interpolate(frame, [150, 180], [200, 0], { extrapolateLeft: 'clamp', extrapolateRight: 'clamp' })}px)`
            }}>
                <h2 style={{ margin: '0 0 10px 0', fontSize: 30 }}>✨ Fun Fact:</h2>
                <p style={{ margin: 0, fontSize: 28 }}>{data.funFact}</p>
            </div>

        </AbsoluteFill>
    );
};
