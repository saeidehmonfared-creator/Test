import React from 'react';

export interface FrescheLogoProps {
  color?: string;
  width?: string | number;
  height?: string | number;
  className?: string;
  /** Stable test selector — applied to the root <svg> element */
  'data-testid'?: string;
}

const FrescheLogo: React.FC<FrescheLogoProps> = ({
  color = 'grey',
  width,
  height,
  className,
  'data-testid': dataTestId = 'fresche-logo',
}) => {
  const svgStyle: React.CSSProperties = {
    width: width ?? '100%',
    height: height ?? 'auto',
    maxWidth: '100%',
    maxHeight: '100%',
    display: 'block',
  };

  const svgFill = ".cls-1{fill: " + color + ";}";

  return (
      <svg style={svgStyle} className={className} id="Layer_1" data-name="Layer 1" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 196.4 67.5" preserveAspectRatio="xMidYMid meet" data-testid={dataTestId}>
          <defs>
              <style>{svgFill}</style>
          </defs>
          <title>fresche-logo</title>
          <polygon className="cls-1"
                   points="22.3 5.5 5.5 5.5 5.5 30.7 22.3 30.7 22.3 36.2 5.5 36.2 5.5 66.9 0 66.9 0 0 22.3 0 22.3 5.5"/>
          <path className="cls-1"
                d="M48,29.4a4,4,0,0,1-1.2,2.9,0.53,0.53,0,0,1-.3.2,0.38,0.38,0,0,0-.2.2,4.9,4.9,0,0,1-2.4.8,4.07,4.07,0,0,1,2.4.8l0.5,0.5A4,4,0,0,1,48,37.7V67H42.5V42a6,6,0,0,0-1.6-4A5.13,5.13,0,0,0,37,36.4H31.3V67H25.8V0h14a8.28,8.28,0,0,1,8.3,8.3V8.4L48,29.4M31.3,5.5V30.7H37a5.52,5.52,0,0,0,3.9-1.6,5.89,5.89,0,0,0,1.6-3.9v-14a6,6,0,0,0-1.6-4A5.13,5.13,0,0,0,37,5.6C37,5.5,31.3,5.5,31.3,5.5Z"
                transform="translate(0 0)"/>
          <polygon className="cls-1"
                   points="74.8 5.5 58.1 5.5 58.1 30.7 74.8 30.7 74.8 36.2 58.1 36.2 58.1 61.4 74.8 61.4 74.8 66.9 52.6 66.9 52.6 0 74.8 0 74.8 5.5"/>
          <path className="cls-1"
                d="M100.3,16.7H94.7V11.2a6,6,0,0,0-1.6-4,5.43,5.43,0,0,0-7.8,0h0a5.44,5.44,0,0,0-1.7,4l0.2,5.5v2.8Q84,26.1,92.2,31.8c5.5,3.7,8.3,9.8,8.1,18.4v8.4a7.85,7.85,0,0,1-2.4,5.8A8.16,8.16,0,0,1,92,66.9H86.5a8.16,8.16,0,0,1-5.9-2.5,7.94,7.94,0,0,1-2.5-5.8V50.2h5.6v5.5a5.6,5.6,0,0,0,9.5,4,6,6,0,0,0,1.6-4V50.2l-0.1-2.8Q94.55,41,86.3,35.1c-5.5-3.8-8.3-9.9-8.2-18.4V8.4a8.16,8.16,0,0,1,2.5-5.9A7.78,7.78,0,0,1,86.4,0h5.5a8.28,8.28,0,0,1,8.3,8.3V8.4l0.1,8.3"
                transform="translate(0 0)"/>
          <path className="cls-1"
                d="M126.1,16.7h-5.5V11.2a6,6,0,0,0-1.6-4,4.8,4.8,0,0,0-3.9-1.6,5.44,5.44,0,0,0-5.6,5.5V55.8a5.44,5.44,0,0,0,5.5,5.6h0.2a5.52,5.52,0,0,0,3.9-1.6,6,6,0,0,0,1.6-4V50.2h5.5v8.4a7.85,7.85,0,0,1-2.4,5.8,8.16,8.16,0,0,1-5.9,2.5h-5.6a8.48,8.48,0,0,1-8.3-8.3V8.4a8.16,8.16,0,0,1,2.5-5.9A7.94,7.94,0,0,1,112.3,0H118a8.28,8.28,0,0,1,8.3,8.3v8.4"
                transform="translate(0 0)"/>
          <polygon className="cls-1"
                   points="135.1 0 135.1 30.7 146.3 30.7 146.3 0 151.9 0 151.9 66.9 146.3 66.9 146.3 36.2 135.1 36.2 135.1 66.9 129.6 66.9 129.6 0 135.1 0"/>
          <polygon className="cls-1"
                   points="178.3 5.5 161.6 5.5 161.6 30.7 178.3 30.7 178.3 36.2 161.6 36.2 161.6 61.4 178.3 61.4 178.3 66.9 156 66.9 156 0 178.3 0 178.3 5.5"/>
          <path className="cls-1"
                d="M193.5,65.8c0.5,0,1.4-.3,1.4-1.8,0-.8-0.2-1.8-1.1-1.8-0.7,0-.8.6-1,1.5l-0.2.9c-0.3,1.4-.6,2.7-2.5,2.7-0.9,0-2.6-.5-2.6-3.2s1.7-3.3,2.7-3.3v1.7c-0.4,0-1.3.2-1.3,1.7a1.33,1.33,0,0,0,1,1.5h0a0.9,0.9,0,0,0,.9-0.9l0.5-2c0.3-1.2.8-2.2,2.3-2.2,2.5,0,2.8,2.6,2.8,3.3,0,3.1-1.8,3.6-2.8,3.6l-0.1-1.7h0Z"
                transform="translate(0 0)"/>
          <path className="cls-1"
                d="M187.4,55.5c0-1.1.5-4,4.4-4s4.4,2.9,4.4,4-0.5,4-4.4,4S187.4,56.7,187.4,55.5Zm7.4,0c0-.9-0.6-2.3-2.9-2.3s-2.9,1.3-2.9,2.3,0.6,2.3,2.9,2.3,2.9-1.3,2.9-2.3h0Z"
                transform="translate(0 0)"/>
          <path className="cls-1" d="M194.5,48.3V44.1H196V50h-8.4V48.3h6.9Z" transform="translate(0 0)"/>
          <path className="cls-1"
                d="M193.1,36.2c2.2,0,3.2,1.3,3.2,3.5a3.78,3.78,0,0,1-1,2.7,3.72,3.72,0,0,1-2,.7h-5.7V41.3h5.5a1.48,1.48,0,0,0,1.7-1.2V39.8a1.54,1.54,0,0,0-1.2-1.7h-6V36.3h5.5V36.2Z"
                transform="translate(0 0)"/>
          <path className="cls-1" d="M196.1,30.9v1.8h-6.9v2.5h-1.5V28.4h1.5v2.5h6.9Z" transform="translate(0 0)"/>
          <path className="cls-1" d="M196.1,25.7v1.8h-8.4V25.7h8.4Z" transform="translate(0 0)"/>
          <path className="cls-1"
                d="M187.4,20.4c0-1.1.5-4,4.4-4s4.4,2.9,4.4,4-0.5,4-4.4,4S187.4,21.5,187.4,20.4Zm7.4,0c0-1-.6-2.3-2.9-2.3s-2.9,1.3-2.9,2.3,0.6,2.3,2.9,2.3,2.9-1.3,2.9-2.3h0Z"
                transform="translate(0 0)"/>
          <path className="cls-1" d="M187.6,9.8V8.2H196V10l-6,3.4h6v1.7h-8.4V13.2l5.9-3.3h0l-5.9-.1h0Z"
                transform="translate(0 0)"/>
          <path className="cls-1"
                d="M193.5,5.3c0.5,0,1.4-.3,1.4-1.8,0-.8-0.2-1.8-1.1-1.8-0.7,0-.8.6-1,1.5l-0.2.9c-0.3,1.4-.6,2.7-2.5,2.7-0.9,0-2.6-.5-2.6-3.2s1.7-3.3,2.7-3.3V2c-0.4,0-1.3.2-1.3,1.7a1.33,1.33,0,0,0,1,1.5h0a0.9,0.9,0,0,0,.9-0.9l0.5-2c0.3-1.1.8-2.2,2.3-2.2,2.5,0,2.8,2.6,2.8,3.3,0,3.1-1.8,3.6-2.8,3.6l-0.1-1.7h0Z"
                transform="translate(0 0)"/>
      </svg>
  );
};

export default FrescheLogo;
export {FrescheLogo};
