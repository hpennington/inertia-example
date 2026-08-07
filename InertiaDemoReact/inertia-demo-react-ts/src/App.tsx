import React, { useState } from "react";
import { CSSProperties } from "react";
import { InertiaContainer, Inertia, useInertia } from "inertia-react";
import landingImage1 from "./landing_image_1.jpg";
import landingImage2 from "./landing_image_2.jpg";

// The editor pushes schemas over the socket in dev mode; standalone builds
// fetch `<baseURL>/animation.json` instead — which is what
// `example/demo.inertia/animations/serve_animations.py` serves.
const isDev = process.env.REACT_APP_INERTIA_DEV !== "false";
const baseURL = process.env.REACT_APP_INERTIA_BASE_URL ?? "http://localhost:8000";

type Theme = {
  name: string;
  accent: string;
  accentSoft: string;
  tint: string;
};

// The demo column is the same width in all three runtimes, so a card
// captured in one editor viewport is the same size as in the others.
// Kept in sync with `ContentView.swift` and `MainActivity.kt`.
const contentWidth = 300;

// The bar is fixed to the bottom of the window, so every screen's column
// carries this much padding to keep its last control clear of it.
const tabBarHeight = 64;

const palette: Theme[] = [
  { name: "Graphite", accent: "rgb(88, 86, 214)", accentSoft: "rgb(140, 138, 240)", tint: "rgba(88, 86, 214, 0.10)" },
  { name: "Amber", accent: "rgb(255, 149, 0)", accentSoft: "rgb(255, 190, 90)", tint: "rgba(255, 149, 0, 0.10)" },
  { name: "Ocean", accent: "rgb(0, 122, 255)", accentSoft: "rgb(90, 170, 255)", tint: "rgba(0, 122, 255, 0.10)" },
  { name: "Moss", accent: "rgb(52, 168, 83)", accentSoft: "rgb(120, 205, 145)", tint: "rgba(52, 168, 83, 0.10)" },
];

const secondaryLabel = "rgba(60,60,67,0.6)";
const tertiaryLabel = "rgba(60,60,67,0.3)";
const separator = "rgba(60,60,67,0.18)";

// The one surface every card on every screen is drawn on, so the four tabs
// read as one app. Mirrors `CardSurface` in `ContentView.swift`.
function cardSurface(theme: Theme, cornerRadius = 20): CSSProperties {
  return {
    background: `linear-gradient(${theme.tint}, ${theme.tint}), white`,
    border: "0.5px solid rgba(255,255,255,0.35)",
    borderRadius: `${cornerRadius}px`,
    boxShadow: "0 8px 14px rgba(0,0,0,0.12)",
    boxSizing: "border-box",
  };
}

function Divider({ inset = 0 }: { inset?: number }) {
  return <div style={{ height: "1px", backgroundColor: separator, marginLeft: `${inset}px` }} />;
}

function Switch({
  isOn,
  theme,
  onChange,
}: {
  isOn: boolean;
  theme: Theme;
  onChange: (value: boolean) => void;
}) {
  const trackStyle: CSSProperties = {
    position: "relative",
    width: "51px",
    height: "31px",
    borderRadius: "16px",
    backgroundColor: isOn ? theme.accent : "rgba(120,120,128,0.32)",
    transition: "background-color 0.25s ease",
    flexShrink: 0,
    cursor: "pointer",
  };

  const knobStyle: CSSProperties = {
    position: "absolute",
    top: "2px",
    left: isOn ? "22px" : "2px",
    width: "27px",
    height: "27px",
    borderRadius: "50%",
    backgroundColor: "white",
    boxShadow: "0 2px 4px rgba(0,0,0,0.2)",
    transition: "left 0.25s ease",
  };

  return (
    <div style={trackStyle} onClick={() => onChange(!isOn)}>
      <div style={knobStyle} />
    </div>
  );
}

function Card({
  id,
  title,
  subtitle,
  theme,
}: {
  id: string;
  title: string;
  subtitle: string;
  theme: Theme;
}) {
  const [isChecked, setIsChecked] = useState(false);

  const cardStyle: CSSProperties = {
    display: "flex",
    flexDirection: "column",
    gap: "14px",
    // Fills the shared column rather than carrying its own width.
    width: "100%",
    padding: "18px",
    ...cardSurface(theme),
  };

  const iconStyle: CSSProperties = {
    display: "flex",
    alignItems: "center",
    justifyContent: "center",
    width: "34px",
    height: "34px",
    borderRadius: "10px",
    backgroundColor: theme.tint,
    color: theme.accent,
    fontSize: "16px",
    flexShrink: 0,
  };

  const titleStyle: CSSProperties = {
    fontSize: "17px",
    lineHeight: "22px",
    fontWeight: 600,
    margin: 0,
  };

  const subtitleStyle: CSSProperties = {
    fontSize: "13px",
    lineHeight: "18px",
    color: secondaryLabel,
    margin: 0,
  };

  return (
    <Inertia id={id}>
      <div style={cardStyle}>
        <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
          <div style={iconStyle}>✦</div>
          <div style={{ display: "flex", flexDirection: "column", gap: "2px" }}>
            <h2 style={titleStyle}>{title}</h2>
            <p style={subtitleStyle}>{subtitle}</p>
          </div>
        </div>

        <Divider />

        <label
          style={{ display: "flex", alignItems: "center", justifyContent: "space-between", cursor: "pointer" }}
        >
          <span
            style={{
              fontSize: "14px",
              lineHeight: "19px",
              fontWeight: 500,
              color: isChecked ? theme.accent : secondaryLabel,
            }}
          >
            {isChecked ? "Enabled" : "Disabled"}
          </span>
          <Switch isOn={isChecked} theme={theme} onChange={setIsChecked} />
        </label>
      </div>
    </Inertia>
  );
}

function PillButton({
  label,
  icon,
  background,
  foreground,
  onClick,
}: {
  label: string;
  icon: string;
  background: string;
  foreground: string;
  onClick: () => void;
}) {
  const [isPressed, setIsPressed] = useState(false);

  const style: CSSProperties = {
    display: "flex",
    alignItems: "center",
    justifyContent: "center",
    gap: "8px",
    width: "100%",
    padding: "14px",
    border: "0.5px solid rgba(255,255,255,0.2)",
    borderRadius: "999px",
    background,
    color: foreground,
    fontSize: "16px",
    lineHeight: "21px",
    fontWeight: 600,
    cursor: "pointer",
    boxShadow: `0 6px 10px rgba(0,0,0,${isPressed ? 0.05 : 0.15})`,
    transform: `scale(${isPressed ? 0.97 : 1})`,
    transition: "transform 0.18s ease, box-shadow 0.18s ease",
    boxSizing: "border-box",
  };

  return (
    <button
      style={style}
      onClick={onClick}
      onPointerDown={() => setIsPressed(true)}
      onPointerUp={() => setIsPressed(false)}
      onPointerLeave={() => setIsPressed(false)}
    >
      <span>{icon}</span>
      {label}
    </button>
  );
}

/// Every screen sits on the same gradient wash so the four tabs read as one app.
///
/// No `overflow` of its own, deliberately. A shape authored past the edge of
/// the card it backs is drawn unclipped — that is the whole point of the
/// coordinates being multiples of the actionable — and an ancestor with any
/// `overflow` other than `visible` cuts the canvas at its box. Scrolling is
/// left to the viewport, so the only thing that ever clips a shape is the
/// window, which is where iOS lands too.
function Screen({ theme, children }: { theme: Theme; children: React.ReactNode }) {
  const backgroundStyle: CSSProperties = {
    minHeight: "100vh",
    background: `linear-gradient(to bottom right, ${theme.accent}47, ${theme.accent}0F, rgba(0,0,0,0)), rgb(242,242,247)`,
    transition: "background 0.45s ease",
    boxSizing: "border-box",
  };

  const contentStyle: CSSProperties = {
    display: "flex",
    flexDirection: "column",
    alignItems: "center",
    gap: "28px",
    width: `${contentWidth}px`,
    padding: `20px 0 ${tabBarHeight + 24}px`,
    margin: "0 auto",
    boxSizing: "border-box",
  };

  return (
    <div style={backgroundStyle}>
      <div style={contentStyle}>{children}</div>
    </div>
  );
}

function SectionHeader({ title, caption }: { title: string; caption: string }) {
  return (
    <div style={{ display: "flex", flexDirection: "column", gap: "2px", width: "100%", paddingTop: "8px" }}>
      <h1 style={{ fontSize: "28px", lineHeight: "34px", fontWeight: 700, margin: 0 }}>{title}</h1>
      <span style={{ fontSize: "13px", lineHeight: "18px", fontWeight: 500, color: secondaryLabel }}>{caption}</span>
    </div>
  );
}

// MARK: - Tab 1 · Home

/// Hero header, the two animated cards, and the trigger controls.
function HomeScreen({
  theme,
  onCycleTheme,
}: {
  theme: Theme;
  onCycleTheme: () => void;
}) {
  const inertia = useInertia();

  // The cards play their track once and hold, rather than looping.
  React.useEffect(() => {
    inertia.isRepeating = false;
  }, [inertia]);

  const avatarStyle: CSSProperties = {
    display: "flex",
    alignItems: "center",
    justifyContent: "center",
    width: "52px",
    height: "52px",
    borderRadius: "50%",
    background: `linear-gradient(${theme.accentSoft}, ${theme.accent})`,
    boxShadow: `0 4px 8px ${theme.accent}4D`,
    color: "white",
    fontSize: "26px",
    flexShrink: 0,
  };

  return (
    <Screen theme={theme}>
      <div style={{ zIndex: 1, display: "flex", alignItems: "center", gap: "14px", width: "100%", paddingTop: "8px" }}>
        <Inertia id={"person"}>
          <div style={avatarStyle}>👤</div>
        </Inertia>
        <div style={{ display: "flex", flexDirection: "column", gap: "1px" }}>
          <h1 style={{ fontSize: "32px", lineHeight: "38px", fontWeight: 700, margin: 0 }}>Inertia Demo</h1>
          <span style={{ fontSize: "13px", lineHeight: "18px", fontWeight: 500, color: secondaryLabel }}>{theme.name}</span>
        </div>
      </div>

      {/* No `overflow` here either — see `Screen`. This is the row the cards sit
          in, so hiding overflow here cut every card's backdrop at the column's
          edge. */}
      <div style={{ zIndex: 2, display: "flex", flexDirection: "column", alignItems: "center", gap: "16px", width: "100%" }}>
        <Card
          id="card0"
          title="Welcome"
          subtitle="Tap trigger to animate."
          theme={theme}
        />
        <Card
          id="card1"
          title="Second Card"
          subtitle="Same animation, own state."
          theme={theme}
        />
      </div>

      <div style={{ display: "flex", flexDirection: "column", gap: "12px", width: "100%" }}>
        <PillButton
          label="Trigger Animation"
          icon="▶"
          background={`linear-gradient(${theme.accentSoft}, ${theme.accent})`}
          foreground="white"
          onClick={() => {
            inertia.restart("card0");
            inertia.restart("card1");
          }}
        />
        <PillButton
          label="Change Theme"
          icon="🎨"
          background="rgba(255,255,255,0.85)"
          foreground={theme.accent}
          onClick={onCycleTheme}
        />
      </div>
    </Screen>
  );
}

// MARK: - Tab 2 · Gallery

type Tile = { title: string; asset: string; symbol: string };

const galleryTiles: Tile[] = [
  { title: "Studio", asset: landingImage1, symbol: "📷" },
  { title: "Harbor", asset: landingImage2, symbol: "🌊" },
  { title: "Atrium", asset: landingImage1, symbol: "🏛" },
  { title: "Dunes", asset: landingImage2, symbol: "🌅" },
];

/// Image-led layout: one wide feature tile over a two-column grid of thumbs.
function GalleryScreen({ theme }: { theme: Theme }) {
  const inertia = useInertia();
  const [selected, setSelected] = useState(0);

  const feature = (
    <Inertia id="galleryFeature">
      <div
        style={{
          display: "flex",
          flexDirection: "column",
          width: "100%",
          overflow: "hidden",
          ...cardSurface(theme),
        }}
      >
        <div style={{ position: "relative", height: "170px" }}>
          <img
            src={galleryTiles[selected].asset}
            alt={galleryTiles[selected].title}
            style={{ width: "100%", height: "100%", objectFit: "cover", display: "block" }}
          />
          <div
            style={{
              position: "absolute",
              inset: 0,
              display: "flex",
              flexDirection: "column",
              justifyContent: "flex-end",
              padding: "14px",
              background: "linear-gradient(to bottom, rgba(0,0,0,0) 50%, rgba(0,0,0,0.55))",
            }}
          >
            <span style={{ fontSize: "20px", lineHeight: "25px", fontWeight: 700, color: "white" }}>
              {galleryTiles[selected].title}
            </span>
            <span style={{ fontSize: "12px", lineHeight: "17px", fontWeight: 500, color: "rgba(255,255,255,0.8)" }}>
              Featured
            </span>
          </div>
        </div>

        <div style={{ display: "flex", alignItems: "center", gap: "10px", padding: "14px" }}>
          {/* The same `homeCard` actionable the SwiftUI demo's `CircleImage`
              carries, nested inside the feature card's own actionable. */}
          <Inertia id="homeCard">
            <img
              src={landingImage2}
              alt="Shot on Inertia"
              style={{ width: "64px", height: "64px", borderRadius: "50%", objectFit: "cover", flexShrink: 0 }}
            />
          </Inertia>
          <div style={{ display: "flex", flexDirection: "column", gap: "2px" }}>
            <span style={{ fontSize: "15px", lineHeight: "20px", fontWeight: 600 }}>Shot on Inertia</span>
            <span style={{ fontSize: "12px", lineHeight: "17px", color: secondaryLabel }}>Edited live in the canvas</span>
          </div>
        </div>
      </div>
    </Inertia>
  );

  const thumb = (tile: Tile, index: number) => (
    <button
      key={index}
      onClick={() => setSelected(index)}
      style={{
        display: "flex",
        flexDirection: "column",
        gap: "8px",
        padding: "10px",
        cursor: "pointer",
        textAlign: "left",
        ...cardSurface(theme, 16),
        outline: `2px solid ${selected === index ? theme.accent : "transparent"}`,
        outlineOffset: "-2px",
      }}
    >
      <img
        src={tile.asset}
        alt={tile.title}
        style={{ width: "100%", height: "72px", objectFit: "cover", borderRadius: "12px", display: "block" }}
      />
      <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
        <span style={{ fontSize: "11px", color: theme.accent }}>{tile.symbol}</span>
        <span style={{ fontSize: "13px", lineHeight: "18px", fontWeight: 600 }}>{tile.title}</span>
      </div>
    </button>
  );

  return (
    <Screen theme={theme}>
      <SectionHeader title="Gallery" caption={`${galleryTiles.length} captures · ${theme.name}`} />

      {feature}

      <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "12px", width: "100%" }}>
        {galleryTiles.map(thumb)}
      </div>

      <PillButton
        label="Replay Entrance"
        icon="↺"
        background="rgba(255,255,255,0.85)"
        foreground={theme.accent}
        onClick={() => inertia.restart("homeCard")}
      />
    </Screen>
  );
}

// MARK: - Tab 3 · Activity

const activityBars: { day: string; value: number }[] = [
  { day: "M", value: 0.45 },
  { day: "T", value: 0.72 },
  { day: "W", value: 0.38 },
  { day: "T", value: 0.91 },
  { day: "F", value: 0.64 },
  { day: "S", value: 0.28 },
  { day: "S", value: 0.55 },
];

const activityFeed: { title: string; detail: string; symbol: string }[] = [
  { title: "Keyframe added", detail: "card0 · 2m ago", symbol: "➕" },
  { title: "Loop duration changed", detail: "card1 · 18m ago", symbol: "⏱" },
  { title: "Shape recolored", detail: "person · 1h ago", symbol: "🖌" },
];

/// Dashboard layout: stat pair, a bar chart built from plain divs, and a feed.
function ActivityScreen({ theme }: { theme: Theme }) {
  const inertia = useInertia();
  const [range, setRange] = useState(1);

  /// The segmented control rescales the same series instead of shipping three
  /// data sets.
  const scaled = (value: number) => {
    switch (range) {
      case 0: return value * 0.55;
      case 2: return Math.min(1, value * 1.25);
      default: return value;
    }
  };

  const stat = (value: string, label: string, symbol: string) => (
    <div
      style={{
        display: "flex",
        flexDirection: "column",
        gap: "6px",
        flex: 1,
        padding: "14px",
        ...cardSurface(theme, 16),
      }}
    >
      <span style={{ fontSize: "14px", color: theme.accent }}>{symbol}</span>
      <span style={{ fontSize: "26px", lineHeight: "31px", fontWeight: 700 }}>{value}</span>
      <span style={{ fontSize: "12px", lineHeight: "17px", fontWeight: 500, color: secondaryLabel }}>{label}</span>
    </div>
  );

  const segment = (label: string, index: number) => (
    <button
      key={index}
      onClick={() => setRange(index)}
      style={{
        flex: 1,
        padding: "6px 0",
        border: "none",
        borderRadius: "7px",
        background: range === index ? "white" : "transparent",
        boxShadow: range === index ? "0 1px 3px rgba(0,0,0,0.15)" : "none",
        color: range === index ? theme.accent : secondaryLabel,
        fontSize: "13px",
        fontWeight: 600,
        cursor: "pointer",
        transition: "background 0.2s ease, color 0.2s ease",
      }}
    >
      {label}
    </button>
  );

  return (
    <Screen theme={theme}>
      <SectionHeader title="Activity" caption="Editor events this week" />

      <Inertia id="activityStats">
        <div style={{ display: "flex", gap: "12px", width: "100%" }}>
          {stat("128", "Frames", "🗂")}
          {stat("6.4s", "Loop", "🔁")}
        </div>
      </Inertia>

      <div style={{ display: "flex", flexDirection: "column", gap: "14px", width: "100%", padding: "16px", ...cardSurface(theme) }}>
        <div
          style={{
            display: "flex",
            gap: "2px",
            padding: "2px",
            borderRadius: "9px",
            backgroundColor: "rgba(120,120,128,0.12)",
          }}
        >
          {["Day", "Week", "Month"].map(segment)}
        </div>

        <div style={{ display: "flex", alignItems: "flex-end", gap: "8px", height: "118px" }}>
          {activityBars.map((bar, index) => (
            <div key={index} style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: "6px", flex: 1 }}>
              <div
                style={{
                  width: "100%",
                  height: `${Math.max(6, 96 * scaled(bar.value))}px`,
                  borderRadius: "5px",
                  background: `linear-gradient(${theme.accentSoft}, ${theme.accent})`,
                  opacity: index === 3 ? 1 : 0.7,
                  transition: "height 0.35s ease",
                }}
              />
              <span style={{ fontSize: "10px", fontWeight: 500, color: secondaryLabel }}>{bar.day}</span>
            </div>
          ))}
        </div>
      </div>

      <div style={{ display: "flex", flexDirection: "column", width: "100%", padding: "4px 0", ...cardSurface(theme) }}>
        {activityFeed.map((item, index) => (
          <React.Fragment key={index}>
            <div style={{ display: "flex", alignItems: "center", gap: "12px", padding: "12px 16px" }}>
              <div
                style={{
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  width: "30px",
                  height: "30px",
                  borderRadius: "50%",
                  backgroundColor: theme.tint,
                  color: theme.accent,
                  fontSize: "13px",
                  flexShrink: 0,
                }}
              >
                {item.symbol}
              </div>
              <div style={{ display: "flex", flexDirection: "column", gap: "2px", flex: 1 }}>
                <span style={{ fontSize: "14px", lineHeight: "19px", fontWeight: 600 }}>{item.title}</span>
                <span style={{ fontSize: "12px", lineHeight: "17px", color: secondaryLabel }}>{item.detail}</span>
              </div>
              <span style={{ fontSize: "11px", fontWeight: 600, color: tertiaryLabel }}>›</span>
            </div>
            {index < activityFeed.length - 1 && <Divider inset={46} />}
          </React.Fragment>
        ))}
      </div>

      <PillButton
        label="Refresh"
        icon="↻"
        background={`linear-gradient(${theme.accentSoft}, ${theme.accent})`}
        foreground="white"
        onClick={() => inertia.restart("activityStats")}
      />
    </Screen>
  );
}

// MARK: - Tab 4 · Profile

/// Settings layout: centered avatar banner, theme swatches, grouped rows.
function ProfileScreen({
  theme,
  themeIndex,
  onSelectTheme,
}: {
  theme: Theme;
  themeIndex: number;
  onSelectTheme: (index: number) => void;
}) {
  const inertia = useInertia();
  const [repeats, setRepeats] = useState(false);
  const [reduceMotion, setReduceMotion] = useState(false);
  const [showsGrid, setShowsGrid] = useState(true);

  React.useEffect(() => {
    inertia.isRepeating = repeats;
  }, [inertia, repeats]);

  const bannerStat = (value: string, label: string) => (
    <div style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: "2px", flex: 1 }}>
      <span style={{ fontSize: "17px", lineHeight: "22px", fontWeight: 600 }}>{value}</span>
      <span style={{ fontSize: "11px", lineHeight: "16px", fontWeight: 500, color: secondaryLabel }}>{label}</span>
    </div>
  );

  const settingRow = (
    title: string,
    symbol: string,
    isOn: boolean,
    onChange: (value: boolean) => void
  ) => (
    <div style={{ display: "flex", alignItems: "center", gap: "12px", padding: "8px 16px" }}>
      <div
        style={{
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          width: "30px",
          height: "30px",
          borderRadius: "9px",
          backgroundColor: theme.tint,
          color: theme.accent,
          fontSize: "13px",
          flexShrink: 0,
        }}
      >
        {symbol}
      </div>
      <span style={{ fontSize: "14px", lineHeight: "19px", fontWeight: 500, flex: 1 }}>{title}</span>
      <Switch isOn={isOn} theme={theme} onChange={onChange} />
    </div>
  );

  return (
    <Screen theme={theme}>
      <div style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: "10px", width: "100%", marginTop: "8px", padding: "22px 0", ...cardSurface(theme) }}>
        <Inertia id="profileAvatar">
          <div
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              width: "72px",
              height: "72px",
              borderRadius: "50%",
              background: `linear-gradient(${theme.accentSoft}, ${theme.accent})`,
              boxShadow: `0 6px 10px ${theme.accent}4D`,
              color: "white",
              fontSize: "36px",
              flexShrink: 0,
            }}
          >
            👤
          </div>
        </Inertia>

        <span style={{ fontSize: "24px", lineHeight: "29px", fontWeight: 700 }}>Hayden</span>
        <span style={{ fontSize: "13px", lineHeight: "18px", fontWeight: 500, color: secondaryLabel }}>
          Inertia · {theme.name} theme
        </span>

        <div style={{ display: "flex", alignItems: "center", width: "100%", paddingTop: "4px" }}>
          {bannerStat("12", "Scenes")}
          <div style={{ width: "1px", height: "26px", backgroundColor: separator }} />
          {bannerStat("48", "Shapes")}
          <div style={{ width: "1px", height: "26px", backgroundColor: separator }} />
          {bannerStat("3", "Runtimes")}
        </div>
      </div>

      <div style={{ display: "flex", flexDirection: "column", gap: "12px", width: "100%", padding: "16px", ...cardSurface(theme) }}>
        <span style={{ fontSize: "13px", lineHeight: "18px", fontWeight: 600, color: secondaryLabel }}>Theme</span>
        <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
          {palette.map((item, index) => (
            <button
              key={index}
              onClick={() => onSelectTheme(index)}
              style={{
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                flex: 1,
                padding: 0,
                border: "none",
                background: "transparent",
                cursor: "pointer",
              }}
            >
              <div
                style={{
                  width: "40px",
                  height: "40px",
                  borderRadius: "50%",
                  background: `linear-gradient(${item.accentSoft}, ${item.accent})`,
                  boxShadow: `inset 0 0 0 0.5px rgba(255,255,255,0.3)`,
                  outline: `2px solid ${themeIndex === index ? item.accent : "transparent"}`,
                  outlineOffset: "4px",
                }}
              />
            </button>
          ))}
        </div>
      </div>

      <div style={{ display: "flex", flexDirection: "column", width: "100%", padding: "4px 0", ...cardSurface(theme) }}>
        {settingRow("Repeat animations", "🔁", repeats, setRepeats)}
        <Divider inset={46} />
        {settingRow("Reduce motion", "🚶", reduceMotion, setReduceMotion)}
        <Divider inset={46} />
        {settingRow("Show canvas grid", "▦", showsGrid, setShowsGrid)}
      </div>

      <PillButton
        label="Replay Avatar"
        icon="✨"
        background={`linear-gradient(${theme.accentSoft}, ${theme.accent})`}
        foreground="white"
        onClick={() => inertia.restart("person")}
      />
    </Screen>
  );
}

// MARK: - Tab bar

const tabs: { title: string; symbol: string }[] = [
  { title: "Home", symbol: "🏠" },
  { title: "Gallery", symbol: "▦" },
  { title: "Activity", symbol: "📊" },
  { title: "Profile", symbol: "👤" },
];

function TabBar({
  theme,
  selected,
  onSelect,
}: {
  theme: Theme;
  selected: number;
  onSelect: (index: number) => void;
}) {
  return (
    <div
      style={{
        position: "fixed",
        left: 0,
        right: 0,
        bottom: 0,
        zIndex: 10,
        display: "flex",
        height: `${tabBarHeight}px`,
        backgroundColor: "rgba(249,249,249,0.94)",
        backdropFilter: "blur(20px)",
        WebkitBackdropFilter: "blur(20px)",
        borderTop: `0.5px solid ${separator}`,
      }}
    >
      {tabs.map((tab, index) => (
        <button
          key={index}
          onClick={() => onSelect(index)}
          style={{
            display: "flex",
            flexDirection: "column",
            alignItems: "center",
            justifyContent: "center",
            gap: "3px",
            flex: 1,
            border: "none",
            background: "transparent",
            color: selected === index ? theme.accent : secondaryLabel,
            cursor: "pointer",
            transition: "color 0.2s ease",
          }}
        >
          <span style={{ fontSize: "20px", lineHeight: "22px", opacity: selected === index ? 1 : 0.55 }}>
            {tab.symbol}
          </span>
          <span style={{ fontSize: "10px", lineHeight: "12px", fontWeight: 500 }}>{tab.title}</span>
        </button>
      ))}
    </div>
  );
}

// MARK: - Root

function DemoContent({
  theme,
  themeIndex,
  setThemeIndex,
  selectedTab,
  setSelectedTab,
}: {
  theme: Theme;
  themeIndex: number;
  setThemeIndex: (index: number) => void;
  selectedTab: number;
  setSelectedTab: (index: number) => void;
}) {
  return (
    <div>
      {selectedTab === 0 && (
        <HomeScreen theme={theme} onCycleTheme={() => setThemeIndex((themeIndex + 1) % palette.length)} />
      )}
      {selectedTab === 1 && <GalleryScreen theme={theme} />}
      {selectedTab === 2 && <ActivityScreen theme={theme} />}
      {selectedTab === 3 && (
        <ProfileScreen theme={theme} themeIndex={themeIndex} onSelectTheme={setThemeIndex} />
      )}

      <TabBar theme={theme} selected={selectedTab} onSelect={setSelectedTab} />
    </div>
  );
}

export default function App() {
  const [themeIndex, setThemeIndex] = useState(0);
  const [selectedTab, setSelectedTab] = useState(0);
  const theme = palette[themeIndex];

  return (
    // Each tab is its own hierarchy, so the editor lists only the actionables
    // on the screen that is up. Matches `ContentView.swift`'s
    // `hierarchyId: "animation_\(selectedTab)"`.
    <InertiaContainer dev={isDev} id={"animation"} hierarchyId={`animation_${selectedTab}`} baseURL={baseURL}>
      <DemoContent
        theme={theme}
        themeIndex={themeIndex}
        setThemeIndex={setThemeIndex}
        selectedTab={selectedTab}
        setSelectedTab={setSelectedTab}
      />
    </InertiaContainer>
  );
}
