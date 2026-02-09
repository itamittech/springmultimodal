import { Composition } from 'remotion';
import { StoryComposition } from './StoryComposition';
import './style.css';

export const RemotionRoot: React.FC = () => {
    return (
        <>
            <Composition
                id="FoodExplorerStory"
                component={StoryComposition}
                durationInFrames={900}
                fps={30}
                width={1080}
                height={1920}
            />
        </>
    );
};
