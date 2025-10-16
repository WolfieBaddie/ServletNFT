 // Tailwind custom config for macOS-like palette
    tailwind.config = {
    theme: {
    extend: {
    colors: {
    mac: {
    window: '#0f1115',
    surface: '#151822',
    border: 'rgba(255,255,255,0.08)',
    fg: '#e6e6e6',
    muted: 'rgba(255,255,255,0.6)',
    accent: '#6aa3ff'
}
},
    boxShadow: {
    mac: '0 10px 30px rgba(0,0,0,0.45)',
    insetTop: 'inset 0 1px 0 rgba(255,255,255,0.08)'
},
    fontFamily: {
    system: [
    '-apple-system', 'SF Pro Text', 'Inter', 'Segoe UI', 'Roboto', 'Helvetica Neue', 'Arial', 'Noto Sans', 'Apple Color Emoji', 'Segoe UI Emoji', 'Segoe UI Symbol'
    ]
}
}
}
}