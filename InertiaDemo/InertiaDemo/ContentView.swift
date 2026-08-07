//
//  ContentView.swift
//  InertiaDemo
//
//  Created by Hayden Pennington on 8/9/24.
//

import Inertia
import SwiftUI

// MARK: - Theme

struct Theme: Equatable {
    var name: String
    var accent: Color
    var tint: Color

    static let all: [Theme] = [
        Theme(name: "Graphite", accent: .indigo, tint: .clear),
        Theme(name: "Amber", accent: .orange, tint: Color.orange.opacity(0.10)),
        Theme(name: "Ocean", accent: .blue, tint: Color.blue.opacity(0.10)),
        Theme(name: "Moss", accent: .green, tint: Color.green.opacity(0.10)),
    ]
}

// MARK: - Shared chrome

struct Card: View {
    @State private var isChecked = false
    var title: String
    var subtitle: String
    var accent: Color
    var tint: Color

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack(spacing: 12) {
                Image(systemName: "sparkles")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundStyle(accent)
                    .frame(width: 34, height: 34)
                    .background(accent.opacity(0.14), in: RoundedRectangle(cornerRadius: 10, style: .continuous))

                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: 17, weight: .semibold))
                    Text(subtitle)
                        .font(.system(size: 13))
                        .foregroundStyle(.secondary)
                }

                Spacer(minLength: 0)
            }

            Divider()
                .opacity(0.5)

            Toggle(isOn: $isChecked) {
                Text(isChecked ? "Enabled" : "Disabled")
                    .font(.system(size: 14, weight: .medium))
                    .foregroundStyle(isChecked ? accent : .secondary)
                    .contentTransition(.opacity)
            }
            .toggleStyle(.switch)
            .tint(accent)
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .cardSurface(tint: tint)
        .animation(.snappy(duration: 0.25), value: isChecked)
    }
}

private struct CardSurface: ViewModifier {
    var tint: Color
    var cornerRadius: CGFloat

    func body(content: Content) -> some View {
        content
            .background {
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .fill(.background)
                    .overlay {
                        RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                            .fill(tint)
                    }
                    .overlay {
                        RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                            .strokeBorder(.white.opacity(0.35), lineWidth: 0.5)
                    }
            }
            .shadow(color: .black.opacity(0.12), radius: 14, x: 0, y: 8)
    }
}

private extension View {
    func cardSurface(tint: Color, cornerRadius: CGFloat = 20) -> some View {
        modifier(CardSurface(tint: tint, cornerRadius: cornerRadius))
    }
}

private struct PillButtonStyle: ButtonStyle {
    var fill: AnyShapeStyle
    var foreground: Color

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 16, weight: .semibold))
            .foregroundStyle(foreground)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 14)
            .background(fill, in: Capsule())
            .overlay {
                Capsule().strokeBorder(.white.opacity(0.2), lineWidth: 0.5)
            }
            .shadow(color: .black.opacity(configuration.isPressed ? 0.05 : 0.15), radius: 10, y: 6)
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .animation(.snappy(duration: 0.18), value: configuration.isPressed)
    }
}

/// Every screen sits on the same gradient wash so the four tabs read as one app.
private struct ScreenBackground: View {
    var theme: Theme

    var body: some View {
        LinearGradient(
            colors: [
                theme.accent.opacity(0.28),
                theme.accent.opacity(0.06),
                Color.clear,
            ],
            startPoint: .topLeading,
            endPoint: .bottom
        )
        #if os(iOS)
        .background(Color(.systemGroupedBackground))
        #endif
        .ignoresSafeArea()
        .animation(.easeInOut(duration: 0.45), value: theme)
    }
}

/// Column width shared by all three runtimes, so a card captured in one
/// editor viewport is the same size as in the others.
/// Kept in sync with `MainActivity.kt` and `App.tsx`.
private let contentWidth: CGFloat = 300

private struct ScreenScroll<Content: View>: View {
    var theme: Theme
    @ViewBuilder var content: Content

    var body: some View {
        ZStack {
            ScreenBackground(theme: theme)

            ScrollView {
                VStack(spacing: 28) {
                    content
                }
                .frame(width: contentWidth)
                .padding(.vertical, 20)
                .padding(.bottom, 24)
                .frame(maxWidth: .infinity)
            }
        }
    }
}

private struct SectionHeader: View {
    var title: String
    var caption: String
    var theme: Theme

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title)
                .font(.system(size: 28, weight: .bold))
                .lineLimit(1)
                .minimumScaleFactor(0.7)
            Text(caption)
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(.secondary)
                .contentTransition(.opacity)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.top, 8)
    }
}

// MARK: - Root

struct ContentView: View {
    @State private var themeIndex = 0
    @State private var selectedTab = 0

    private var theme: Theme { Theme.all[themeIndex] }

    var body: some View {
        InertiaContainer(
            dev: AppEnvironment.isInertiaEditor,
            id: "animation",
            hierarchyId: "animation_\(selectedTab)"
        ) {
            TabView(selection: $selectedTab) {
                
                HomeScreen(theme: theme, themeIndex: $themeIndex)
                    .tabItem { Label("Home", systemImage: "house.fill") }
                    .tag(0)

                GalleryScreen(theme: theme)
                    .tabItem { Label("Gallery", systemImage: "square.grid.2x2.fill") }
                    .tag(1)

                ActivityScreen(theme: theme)
                    .tabItem { Label("Activity", systemImage: "chart.bar.fill") }
                    .tag(2)

                ProfileScreen(theme: theme, themeIndex: $themeIndex)
                    .tabItem { Label("Profile", systemImage: "person.crop.circle.fill") }
                    .tag(3)
            }
            .tint(theme.accent)
        }
        
    }
}

// MARK: - Tab 1 · Home

/// Hero header, the two animated cards, and the trigger controls.
private struct HomeScreen: View {
    @Environment(\.inertiaDataModel) private var inertiaDM: InertiaDataModel!
    var theme: Theme
    @Binding var themeIndex: Int

    var body: some View {
        ScreenScroll(theme: theme) {
            header

            VStack(spacing: 16) {
                Card(
                    title: "Welcome",
                    subtitle: "Tap trigger to animate.",
                    accent: theme.accent,
                    tint: theme.tint
                )
                .inertia("card0")
                .onAppear {
                    inertiaDM.isRepeating = false
                }

                Card(
                    title: "Second Card",
                    subtitle: "Same animation, own state.",
                    accent: theme.accent,
                    tint: theme.tint
                )
                .inertia("card1")
            }

            controls
        }
    }

    private var header: some View {
        HStack(spacing: 14) {
            Image(systemName: "person.circle.fill")
                .font(.system(size: 52))
                .foregroundStyle(theme.accent.gradient)
                .shadow(color: theme.accent.opacity(0.3), radius: 8, y: 4)
                .inertia("person")

            VStack(alignment: .leading, spacing: 2) {
                Text("Inertia Demo")
                    .font(.system(size: 32, weight: .bold))
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
                Text(theme.name)
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(.secondary)
                    .contentTransition(.opacity)
            }

            Spacer(minLength: 0)
        }
        .padding(.top, 8)
    }

    private var controls: some View {
        VStack(spacing: 12) {
            Button {
                inertiaDM.restart("card0")
                inertiaDM.restart("card1")
            } label: {
                Label("Trigger Animation", systemImage: "play.fill")
            }
            .buttonStyle(
                PillButtonStyle(
                    fill: AnyShapeStyle(theme.accent.gradient),
                    foreground: .white
                )
            )

            Button {
                withAnimation(.snappy) {
                    themeIndex = (themeIndex + 1) % Theme.all.count
                }
            } label: {
                Label("Change Theme", systemImage: "paintpalette.fill")
            }
            .buttonStyle(
                PillButtonStyle(
                    fill: AnyShapeStyle(.background.secondary),
                    foreground: theme.accent
                )
            )
        }
        .padding(.top, 4)
    }
}

// MARK: - Tab 2 · Gallery

/// Image-led layout: one wide feature tile over a two-column grid of thumbs.
private struct GalleryScreen: View {
    @Environment(\.inertiaDataModel) private var inertiaDM: InertiaDataModel!
    var theme: Theme
    @State private var selected = 0

    private static let tiles: [(title: String, asset: String, symbol: String)] = [
        ("Studio", "landing_image_1", "camera.macro"),
        ("Harbor", "landing_image_2", "water.waves"),
        ("Atrium", "landing_image_1", "building.columns"),
        ("Dunes", "landing_image_2", "sun.horizon.fill"),
    ]

    var body: some View {
        ScreenScroll(theme: theme) {
            SectionHeader(title: "Gallery", caption: "\(Self.tiles.count) captures · \(theme.name)", theme: theme)

            feature

            LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 12) {
                ForEach(Array(Self.tiles.enumerated()), id: \.offset) { index, tile in
                    thumb(index: index, tile: tile)
                }
            }

            Button {
                inertiaDM.restart("homeCard")
            } label: {
                Label("Replay Entrance", systemImage: "arrow.counterclockwise")
            }
            .buttonStyle(
                PillButtonStyle(
                    fill: AnyShapeStyle(.background.secondary),
                    foreground: theme.accent
                )
            )
        }
    }

    private var feature: some View {
        VStack(alignment: .leading, spacing: 0) {
            Image(Self.tiles[selected].asset, bundle: .main)
                .resizable()
                .aspectRatio(contentMode: .fill)
                .frame(height: 170)
                .clipped()
                .overlay(alignment: .bottomLeading) {
                    LinearGradient(
                        colors: [.clear, .black.opacity(0.55)],
                        startPoint: .center,
                        endPoint: .bottom
                    )
                    .overlay(alignment: .bottomLeading) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(Self.tiles[selected].title)
                                .font(.system(size: 20, weight: .bold))
                                .foregroundStyle(.white)
                            Text("Featured")
                                .font(.system(size: 12, weight: .medium))
                                .foregroundStyle(.white.opacity(0.8))
                        }
                        .padding(14)
                    }
                }

            HStack(spacing: 10) {
                CircleImage()

                VStack(alignment: .leading, spacing: 2) {
                    Text("Shot on Inertia")
                        .font(.system(size: 15, weight: .semibold))
                    Text("Edited live in the canvas")
                        .font(.system(size: 12))
                        .foregroundStyle(.secondary)
                }

                Spacer(minLength: 0)
            }
            .padding(14)
        }
        .frame(maxWidth: .infinity)
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
        .cardSurface(tint: theme.tint)
        .inertia("galleryFeature")
        .animation(.snappy(duration: 0.3), value: selected)
    }

    private func thumb(index: Int, tile: (title: String, asset: String, symbol: String)) -> some View {
        Button {
            withAnimation(.snappy) { selected = index }
        } label: {
            VStack(alignment: .leading, spacing: 8) {
                Image(tile.asset, bundle: .main)
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .frame(height: 72)
                    .frame(maxWidth: .infinity)
                    .clipped()
                    .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))

                HStack(spacing: 6) {
                    Image(systemName: tile.symbol)
                        .font(.system(size: 11, weight: .semibold))
                        .foregroundStyle(theme.accent)
                    Text(tile.title)
                        .font(.system(size: 13, weight: .semibold))
                    Spacer(minLength: 0)
                }
            }
            .padding(10)
            .cardSurface(tint: theme.tint, cornerRadius: 16)
            .overlay {
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .strokeBorder(theme.accent.opacity(selected == index ? 0.9 : 0), lineWidth: 2)
            }
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Tab 3 · Activity

/// Dashboard layout: stat pair, a bar chart built from plain shapes, and a feed.
private struct ActivityScreen: View {
    @Environment(\.inertiaDataModel) private var inertiaDM: InertiaDataModel!
    var theme: Theme
    @State private var range = 1

    private static let bars: [(day: String, value: Double)] = [
        ("M", 0.45), ("T", 0.72), ("W", 0.38), ("T", 0.91), ("F", 0.64), ("S", 0.28), ("S", 0.55),
    ]

    private static let feed: [(title: String, detail: String, symbol: String)] = [
        ("Keyframe added", "card0 · 2m ago", "plus.diamond.fill"),
        ("Loop duration changed", "card1 · 18m ago", "timer"),
        ("Shape recolored", "person · 1h ago", "paintbrush.fill"),
    ]

    var body: some View {
        ScreenScroll(theme: theme) {
            SectionHeader(title: "Activity", caption: "Editor events this week", theme: theme)

            HStack(spacing: 12) {
                stat(value: "128", label: "Frames", symbol: "square.stack.3d.up.fill")
                stat(value: "6.4s", label: "Loop", symbol: "arrow.triangle.2.circlepath")
            }
            .inertia("activityStats")

            chart

            VStack(spacing: 0) {
                ForEach(Array(Self.feed.enumerated()), id: \.offset) { index, item in
                    feedRow(item)
                    if index < Self.feed.count - 1 {
                        Divider().opacity(0.5).padding(.leading, 46)
                    }
                }
            }
            .padding(.vertical, 4)
            .cardSurface(tint: theme.tint)

            Button {
                inertiaDM.restart("activityStats")
            } label: {
                Label("Refresh", systemImage: "arrow.clockwise")
            }
            .buttonStyle(
                PillButtonStyle(
                    fill: AnyShapeStyle(theme.accent.gradient),
                    foreground: .white
                )
            )
        }
    }

    private func stat(value: String, label: String, symbol: String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Image(systemName: symbol)
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(theme.accent)
            Text(value)
                .font(.system(size: 26, weight: .bold))
                .contentTransition(.numericText())
            Text(label)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(.secondary)
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .cardSurface(tint: theme.tint, cornerRadius: 16)
    }

    private var chart: some View {
        VStack(alignment: .leading, spacing: 14) {
            Picker("Range", selection: $range) {
                Text("Day").tag(0)
                Text("Week").tag(1)
                Text("Month").tag(2)
            }
            .pickerStyle(.segmented)

            HStack(alignment: .bottom, spacing: 8) {
                ForEach(Array(Self.bars.enumerated()), id: \.offset) { index, bar in
                    VStack(spacing: 6) {
                        RoundedRectangle(cornerRadius: 5, style: .continuous)
                            .fill(theme.accent.gradient)
                            .frame(height: max(6, 96 * scaled(bar.value)))
                            .opacity(index == 3 ? 1 : 0.7)
                        Text(bar.day)
                            .font(.system(size: 10, weight: .medium))
                            .foregroundStyle(.secondary)
                    }
                    .frame(maxWidth: .infinity)
                }
            }
            .frame(height: 118, alignment: .bottom)
            .animation(.snappy(duration: 0.35), value: range)
        }
        .padding(16)
        .cardSurface(tint: theme.tint)
    }

    /// The segmented control rescales the same series instead of shipping three data sets.
    private func scaled(_ value: Double) -> Double {
        switch range {
        case 0: return value * 0.55
        case 2: return min(1, value * 1.25)
        default: return value
        }
    }

    private func feedRow(_ item: (title: String, detail: String, symbol: String)) -> some View {
        HStack(spacing: 12) {
            Image(systemName: item.symbol)
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(theme.accent)
                .frame(width: 30, height: 30)
                .background(theme.accent.opacity(0.14), in: Circle())

            VStack(alignment: .leading, spacing: 2) {
                Text(item.title)
                    .font(.system(size: 14, weight: .semibold))
                Text(item.detail)
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)
            }

            Spacer(minLength: 0)

            Image(systemName: "chevron.right")
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(.tertiary)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
    }
}

// MARK: - Tab 4 · Profile

/// Settings layout: centered avatar banner, theme swatches, grouped rows.
private struct ProfileScreen: View {
    @Environment(\.inertiaDataModel) private var inertiaDM: InertiaDataModel!
    var theme: Theme
    @Binding var themeIndex: Int

    @State private var repeats = false
    @State private var reduceMotion = false
    @State private var showsGrid = true

    var body: some View {
        ScreenScroll(theme: theme) {
            banner

            swatches

            VStack(spacing: 0) {
                settingRow("Repeat animations", symbol: "repeat", isOn: $repeats)
                Divider().opacity(0.5).padding(.leading, 46)
                settingRow("Reduce motion", symbol: "figure.walk.motion", isOn: $reduceMotion)
                Divider().opacity(0.5).padding(.leading, 46)
                settingRow("Show canvas grid", symbol: "grid", isOn: $showsGrid)
            }
            .padding(.vertical, 4)
            .cardSurface(tint: theme.tint)

            Button {
                inertiaDM.restart("person")
            } label: {
                Label("Replay Avatar", systemImage: "sparkles")
            }
            .buttonStyle(
                PillButtonStyle(
                    fill: AnyShapeStyle(theme.accent.gradient),
                    foreground: .white
                )
            )
        }
        .onChange(of: repeats) { _, newValue in
            inertiaDM.isRepeating = newValue
        }
    }

    private var banner: some View {
        VStack(spacing: 10) {
            Image(systemName: "person.circle.fill")
                .font(.system(size: 72))
                .foregroundStyle(theme.accent.gradient)
                .shadow(color: theme.accent.opacity(0.3), radius: 10, y: 6)
                .inertia("profileAvatar")

            Text("Hayden")
                .font(.system(size: 24, weight: .bold))

            Text("Inertia · \(theme.name) theme")
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(.secondary)
                .contentTransition(.opacity)

            HStack(spacing: 0) {
                bannerStat("12", "Scenes")
                Divider().frame(height: 26).opacity(0.5)
                bannerStat("48", "Shapes")
                Divider().frame(height: 26).opacity(0.5)
                bannerStat("3", "Runtimes")
            }
            .padding(.top, 4)
        }
        .padding(.vertical, 22)
        .frame(maxWidth: .infinity)
        .cardSurface(tint: theme.tint)
        .padding(.top, 8)
    }

    private func bannerStat(_ value: String, _ label: String) -> some View {
        VStack(spacing: 2) {
            Text(value)
                .font(.system(size: 17, weight: .semibold))
            Text(label)
                .font(.system(size: 11, weight: .medium))
                .foregroundStyle(.secondary)
        }
        .frame(maxWidth: .infinity)
    }

    private var swatches: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Theme")
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(.secondary)

            HStack(spacing: 12) {
                ForEach(Array(Theme.all.enumerated()), id: \.offset) { index, item in
                    Button {
                        withAnimation(.snappy) { themeIndex = index }
                    } label: {
                        Circle()
                            .fill(item.accent.gradient)
                            .frame(width: 40, height: 40)
                            .overlay {
                                Circle().strokeBorder(.white.opacity(0.3), lineWidth: 0.5)
                            }
                            .overlay {
                                Circle()
                                    .strokeBorder(item.accent, lineWidth: 2)
                                    .padding(-4)
                                    .opacity(themeIndex == index ? 1 : 0)
                            }
                    }
                    .buttonStyle(.plain)
                    .frame(maxWidth: .infinity)
                }
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .cardSurface(tint: theme.tint)
    }

    private func settingRow(_ title: String, symbol: String, isOn: Binding<Bool>) -> some View {
        Toggle(isOn: isOn) {
            HStack(spacing: 12) {
                Image(systemName: symbol)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(theme.accent)
                    .frame(width: 30, height: 30)
                    .background(theme.accent.opacity(0.14), in: RoundedRectangle(cornerRadius: 9, style: .continuous))

                Text(title)
                    .font(.system(size: 14, weight: .medium))
            }
        }
        .toggleStyle(.switch)
        .tint(theme.accent)
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
    }
}

#Preview {
    ContentView()
}
