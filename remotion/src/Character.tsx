import { spring, useCurrentFrame, useVideoConfig } from 'remotion';
import React from 'react';

export const Character: React.FC = () => {
    const frame = useCurrentFrame();
    const { fps } = useVideoConfig();

    // Bobbing animation
    const bob = Math.sin(frame / 5) * 10;

    return (
        <div style={{
            transform: `translateY(${bob}px)`,
            filter: 'drop-shadow(0 10px 20px rgba(0,0,0,0.2))'
        }}>
            {/* Simple SVG Bunny/Chef Character */}
            <svg width="300" height="300" viewBox="0 0 200 200" xmlns="http://www.w3.org/2000/svg">
                <g>
                    {/* Ears */}
                    <ellipse cx="70" cy="50" rx="15" ry="40" fill="#fff" stroke="#333" strokeWidth="3" />
                    <ellipse cx="130" cy="50" rx="15" ry="40" fill="#fff" stroke="#333" strokeWidth="3" />
                    <ellipse cx="70" cy="50" rx="8" ry="30" fill="#FFD1DC" />
                    <ellipse cx="130" cy="50" rx="8" ry="30" fill="#FFD1DC" />

                    {/* Head */}
                    <circle cx="100" cy="100" r="60" fill="#fff" stroke="#333" strokeWidth="3" />

                    {/* Eyes */}
                    <circle cx="80" cy="90" r="5" fill="#333" />
                    <circle cx="120" cy="90" r="5" fill="#333" />

                    {/* Nose & Mouth */}
                    <circle cx="100" cy="110" r="3" fill="#FF6B6B" />
                    <path d="M 90 120 Q 100 130 110 120" stroke="#333" strokeWidth="2" fill="none" />

                    {/* Chef Hat */}
                    <path d="M 70 60 Q 100 20 130 60 L 130 70 L 70 70 Z" fill="#fff" stroke="#333" strokeWidth="3" />
                    <path d="M 70 60 Q 60 40 80 30 Q 100 10 120 30 Q 140 40 130 60" fill="#fff" stroke="#333" strokeWidth="3" />

                    {/* Bow Tie */}
                    <path d="M 100 150 L 80 140 L 80 160 Z" fill="#FF6B6B" stroke="#333" strokeWidth="2" />
                    <path d="M 100 150 L 120 140 L 120 160 Z" fill="#FF6B6B" stroke="#333" strokeWidth="2" />
                    <circle cx="100" cy="150" r="5" fill="#C0392B" />
                </g>
            </svg>
        </div>
    );
};
