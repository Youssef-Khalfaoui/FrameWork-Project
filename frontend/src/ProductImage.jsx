import React, { useEffect, useState } from 'react';
import { Package } from 'lucide-react';
import { getLocalFallbackImage, isOriginKnownOffline, markOriginFailed } from './imageFallback';

export default function ProductImage({
  src,
  alt,
  categories,
  style,
  loading,
  fallbackSize = 36,
  fallbackColor = '#9ca3af',
  fallbackWrapper,
}) {
  const localFallback = getLocalFallbackImage(src, categories);
  const getInitialSrc = () => {
    if (!src) return localFallback;
    if (isOriginKnownOffline(src) && localFallback) return localFallback;
    return src;
  };

  const [currentSrc, setCurrentSrc] = useState(getInitialSrc);

  useEffect(() => {
    setCurrentSrc(getInitialSrc());
  }, [src, localFallback]);

  if (!currentSrc) {
    if (fallbackWrapper) return fallbackWrapper;
    return <Package size={fallbackSize} color={fallbackColor} />;
  }

  const handleError = () => {
    markOriginFailed(currentSrc);
    if (localFallback && currentSrc !== localFallback) {
      setCurrentSrc(localFallback);
    } else {
      setCurrentSrc(null);
    }
  };

  return (
    <img
      key={currentSrc}
      src={currentSrc}
      alt={alt}
      style={style}
      loading={loading}
      onError={handleError}
    />
  );
}
