// Keep normal controls clickable; only empty calendar space starts a mouse drag.
export function enableDragScroll(root = document) {
  const view = root.defaultView;
  let gesture = null;
  let suppressedClick = null;

  function finish(suppressClick = false) {
    if (!gesture) return;
    const { element, pointerId, moved } = gesture;
    gesture = null;
    element.classList.remove('is-dragging');
    if (suppressClick && moved) suppressedClick = { element, until: performance.now() + 300 };
    if (element.hasPointerCapture(pointerId)) element.releasePointerCapture(pointerId);
  }

  function refresh() {
    if (gesture && !gesture.element.isConnected) finish();
    for (const element of root.querySelectorAll('.matrix-scroll')) {
      element.classList.toggle('can-drag', element.scrollWidth > element.clientWidth + 1);
    }
  }

  root.addEventListener('pointerdown', event => {
    if (event.pointerType !== 'mouse' || event.button !== 0) return;
    finish();
    suppressedClick = null;
    const element = event.target.closest('.matrix-scroll');
    if (!element || element.scrollWidth <= element.clientWidth + 1) return;
    if (event.target.closest('input, button, a, select, textarea, label, [contenteditable="true"]')) return;
    if (event.altKey || event.ctrlKey || event.metaKey || event.shiftKey) return;
    // Let the native scrollbar keep its own interaction.
    const bounds = element.getBoundingClientRect();
    if (event.clientY >= bounds.top + element.clientTop + element.clientHeight) return;
    if (event.clientX >= bounds.left + element.clientLeft + element.clientWidth) return;
    gesture = {
      element,
      pointerId: event.pointerId,
      startX: event.clientX,
      startScroll: element.scrollLeft,
      moved: false,
    };
    event.preventDefault();
  });

  root.addEventListener('pointermove', event => {
    if (!gesture || event.pointerId !== gesture.pointerId) return;
    if (!(event.buttons & 1)) {
      finish();
      return;
    }
    const distance = event.clientX - gesture.startX;
    if (!gesture.moved) {
      if (Math.abs(distance) < 5) return;
      gesture.moved = true;
      gesture.element.classList.add('is-dragging');
      gesture.element.setPointerCapture(event.pointerId);
    }
    gesture.element.scrollLeft = gesture.startScroll - distance;
    event.preventDefault();
  }, { passive: false });

  root.addEventListener('pointerup', event => {
    if (gesture?.pointerId === event.pointerId) finish(true);
  });
  root.addEventListener('pointercancel', event => {
    if (gesture?.pointerId === event.pointerId) finish();
  });
  root.addEventListener('lostpointercapture', event => {
    if (gesture?.pointerId === event.pointerId) finish();
  });
  root.addEventListener('click', event => {
    const suppressed = suppressedClick;
    suppressedClick = null;
    if (suppressed && performance.now() <= suppressed.until && suppressed.element.contains(event.target)) {
      event.preventDefault();
      event.stopImmediatePropagation();
    }
  }, true);
  view.addEventListener('blur', () => finish());
  view.addEventListener('resize', refresh);
  return refresh;
}
