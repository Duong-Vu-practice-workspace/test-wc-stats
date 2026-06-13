import streamlit as st
import requests
import pandas as pd
import plotly.express as px
import plotly.graph_objects as go
import json
import os

BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:8080/api")

st.set_page_config(page_title="WC Stats 2026", layout="wide", page_icon="⚽")

# ========== API HELPERS ==========
def api_get(endpoint, params=None):
    try:
        r = requests.get(f"{BACKEND_URL}{endpoint}", params=params, timeout=30)
        r.raise_for_status()
        return r.json()
    except Exception as e:
        st.error(f"API error: {e}")
        return None

def api_post(endpoint):
    try:
        r = requests.post(f"{BACKEND_URL}{endpoint}", timeout=30)
        r.raise_for_status()
        return r.json()
    except Exception as e:
        st.error(f"API error: {e}")
        return None

def to_df(data):
    if not data:
        return pd.DataFrame()
    return pd.DataFrame(data)

# ========== SIDEBAR ==========
if 'pending_match_id' in st.session_state:
    st.session_state['nav_page'] = "🎯 Match Detail"
    del st.session_state['pending_match_id']

st.sidebar.title("⚽ WC Stats 2026")
page = st.sidebar.radio("Navigate", [
    "🏠 Dashboard",
    "📊 Standings",
    "⚽ Matches",
    "🎯 Match Detail",
    "👤 Player Stats",
    "🏟️ Team Stats",
    "🔄 Sync Data"
], key="nav_page")

# ========== DASHBOARD ==========
if page == "🏠 Dashboard":
    st.title("🏆 FIFA World Cup 2026 Stats")

    dashboard = api_get("/stats/dashboard")
    if dashboard:
        col1, col2, col3, col4 = st.columns(4)
        col1.metric("Total Matches", dashboard.get("totalMatches", 0))
        col2.metric("Finished", dashboard.get("finishedMatches", 0))
        col3.metric("Teams", dashboard.get("totalTeams", 0))
        col4.metric("Players", dashboard.get("totalPlayers", 0))

    st.divider()

    st.subheader("🥇 Top Scorers")
    scorers = to_df(api_get("/stats/top-scorers"))
    if not scorers.empty:
        fig = px.bar(scorers, x='playerName', y='goals', color='teamName',
                     title="Top Goal Scorers", labels={'playerName': 'Player', 'goals': 'Goals'})
        st.plotly_chart(fig, use_container_width=True)

    st.subheader("📅 Recent Results")
    recent = to_df(api_get("/matches", params={"status": "finished"}))
    if not recent.empty:
        display = recent[['homeTeamName', 'homeScore', 'awayScore', 'awayTeamName', 'utcTime', 'groupName']].head(10)
        display.columns = ['Home', 'HG', 'AG', 'Away', 'Date', 'Group']
        st.dataframe(display, use_container_width=True, hide_index=True)

# ========== STANDINGS ==========
elif page == "📊 Standings":
    st.title("📊 Group Standings")

    groups = api_get("/standings/groups")
    if not groups:
        st.warning("No standings data. Run sync first.")
    else:
        selected_groups = st.multiselect("Select Groups", groups, default=groups[:4])

        for grp in selected_groups:
            st.subheader(f"Group {grp}")
            standings = to_df(api_get("/standings", params={"group": grp}))
            if not standings.empty:
                rename_map = {'position': '#', 'teamName': 'Team', 'played': 'P', 'wins': 'W',
                              'draws': 'D', 'losses': 'L', 'goalDiff': 'GD', 'points': 'Pts',
                              'scoresStr': 'Score', 'xg': 'xG', 'xgConceded': 'xGC', 'xgDiff': 'xGD'}
                display_df = standings.rename(columns=rename_map)
                show_cols = ['#', 'Team', 'P', 'W', 'D', 'L', 'GD', 'Pts', 'Score']
                if 'xg' in standings.columns:
                    show_cols += ['xG', 'xGC', 'xGD']
                st.dataframe(display_df[show_cols], use_container_width=True, hide_index=True)

        if selected_groups:
            st.subheader("📈 Points Comparison")
            all_data = []
            for grp in selected_groups:
                s = to_df(api_get("/standings", params={"group": grp}))
                if not s.empty:
                    all_data.append(s[['teamName', 'groupName', 'points', 'goalDiff']])
            if all_data:
                all_standings = pd.concat(all_data, ignore_index=True)
                fig = px.bar(all_standings, x='teamName', y='points', color='groupName',
                            title="Points by Team", labels={'teamName': 'Team', 'points': 'Points'})
                st.plotly_chart(fig, use_container_width=True)

# ========== MATCHES ==========
elif page == "⚽ Matches":
    st.title("⚽ Matches")

    status = st.selectbox("Status", ["All", "Finished", "Live"])
    params = {}
    if status == "Finished":
        params['status'] = 'finished'
    elif status == "Live":
        params['status'] = 'live'

    matches = to_df(api_get("/matches", params=params))

    if not matches.empty:
        display = matches[['homeTeamName', 'homeScore', 'awayScore', 'awayTeamName', 'utcTime', 'groupName', 'roundName', 'statusShort']].copy()
        display['homeTeamName'] = display['homeTeamName'].fillna('TBD')
        display['awayTeamName'] = display['awayTeamName'].fillna('TBD')
        display.columns = ['Home', 'HG', 'AG', 'Away', 'Date', 'Group', 'Round', 'Status']
        st.dataframe(display, use_container_width=True, hide_index=True)

        match_ids = matches['id'].tolist()
        home_names = matches['homeTeamName'].fillna('TBD').tolist()
        away_names = matches['awayTeamName'].fillna('TBD').tolist()
        selected_match = st.selectbox("Select match for detail", match_ids,
                                       format_func=lambda x: f"{home_names[match_ids.index(x)]} vs {away_names[match_ids.index(x)]} ({x})")
        if st.button("View Match Detail"):
            st.session_state['pending_match_id'] = selected_match
            st.rerun()
    else:
        st.info("No matches found. Run sync first.")

# ========== MATCH DETAIL ==========
elif page == "🎯 Match Detail":
    st.title("🎯 Match Detail")

    all_matches = to_df(api_get("/matches"))
    if all_matches.empty:
        st.warning("No matches found. Run sync first.")
    else:
        def match_label(r):
            home = r.get('homeTeamName') or 'TBD'
            away = r.get('awayTeamName') or 'TBD'
            score = f" ({r.get('homeScore', '?')}-{r.get('awayScore', '?')})" if r.get('homeScore') is not None else ""
            return f"{home} vs {away}{score}"

        match_options = {match_label(r): r['id'] for _, r in all_matches.iterrows()}
        labels = list(match_options.keys())

        default_idx = 0
        if 'selected_match' in st.session_state:
            sm = st.session_state['selected_match']
            for i, (label, mid) in enumerate(match_options.items()):
                if mid == sm:
                    default_idx = i
                    break
            del st.session_state['selected_match']

        selected_label = st.selectbox("Select Match", labels, index=default_idx)
        match_id = match_options[selected_label]

        match_info = api_get(f"/matches/{match_id}")
        if match_info:
            home = match_info.get('homeTeamName') or 'TBD'
            away = match_info.get('awayTeamName') or 'TBD'
            col1, col2, col3 = st.columns([2, 1, 2])
            with col1:
                st.subheader(home)
            with col2:
                st.subheader(f"{match_info.get('homeScore', '?')} - {match_info.get('awayScore', '?')}")
            with col3:
                st.subheader(away)

        tab1, tab2, tab3, tab4 = st.tabs(["📊 Stats", "🎯 Shots", "👤 Players", "📋 Events"])

        with tab1:
            st.subheader("Match Statistics")
            stats = to_df(api_get(f"/matches/{match_id}/stats"))
            if not stats.empty:
                stats_display = stats[['title', 'homeValue', 'awayValue']].rename(
                    columns={'title': 'Stat', 'homeValue': 'Home', 'awayValue': 'Away'})
                st.dataframe(stats_display, use_container_width=True, hide_index=True)

                numeric_stats = []
                for _, row in stats.iterrows():
                    try:
                        hv = float(row['homeValue']) if row['homeValue'] else 0
                        av = float(row['awayValue']) if row['awayValue'] else 0
                        numeric_stats.append({'Stat': row['title'], 'Home': hv, 'Away': av})
                    except (ValueError, TypeError):
                        pass

                if numeric_stats:
                    chart_df = pd.DataFrame(numeric_stats)
                    fig = go.Figure()
                    fig.add_trace(go.Bar(name='Home', x=chart_df['Stat'], y=chart_df['Home'], marker_color='#3b82f6'))
                    fig.add_trace(go.Bar(name='Away', x=chart_df['Stat'], y=chart_df['Away'], marker_color='#ef4444'))
                    fig.update_layout(barmode='group', title="Match Stats Comparison")
                    st.plotly_chart(fig, use_container_width=True)
            else:
                st.info("No match statistics available. Match details may not have been synced yet.")

        with tab2:
            st.subheader("Shot Map")
            shots = to_df(api_get(f"/matches/{match_id}/shots"))
            if not shots.empty:
                fig = go.Figure()
                fig.add_shape(type="rect", x0=0, y0=0, x1=105, y1=68, line=dict(color="white", width=2))
                fig.add_shape(type="rect", x0=105-16.5, y0=68/2-20.15, x1=105, y1=68/2+20.15, line=dict(color="white", width=1))
                fig.add_shape(type="rect", x0=105-5.5, y0=68/2-9.16, x1=105, y1=68/2+9.16, line=dict(color="white", width=1))
                fig.add_shape(type="circle", x0=52.5-9.15, y0=34-9.15, x1=52.5+9.15, y1=34+9.15, line=dict(color="white", width=1))

                home_team_id = match_info.get('homeTeamId') if match_info else None
                away_team_id = match_info.get('awayTeamId') if match_info else None

                for _, shot in shots.iterrows():
                    x = (shot['x'] / 100) * 105 if shot['x'] else 52.5
                    y = (shot['y'] / 100) * 68 if shot['y'] else 34
                    is_home = shot['teamId'] == home_team_id

                    color = '#3b82f6' if is_home else '#ef4444'
                    symbol = 'circle'
                    size = 12
                    opacity = 0.7

                    if shot['eventType'] == 'Goal':
                        color = '#22c55e' if is_home else '#f97316'
                        size = 16
                        symbol = 'star'
                    elif shot.get('isOnTarget'):
                        opacity = 0.9
                    else:
                        opacity = 0.4

                    fig.add_trace(go.Scatter(
                        x=[x], y=[y], mode='markers',
                        marker=dict(size=size, color=color, symbol=symbol, opacity=opacity,
                                  line=dict(width=1, color='white')),
                        text=f"{shot['playerName']} ({shot['min']}')<br>xG: {shot.get('expectedGoals', 0) or 0:.2f}<br>{shot['eventType']}",
                        hoverinfo='text', showlegend=False
                    ))

                fig.update_layout(
                    title="Shot Map",
                    xaxis=dict(range=[0, 105], showgrid=False, zeroline=False, showticklabels=False),
                    yaxis=dict(range=[0, 68], showgrid=False, zeroline=False, showticklabels=False),
                    plot_bgcolor='#1a472a', height=500, margin=dict(l=20, r=20, t=40, b=20)
                )
                st.plotly_chart(fig, use_container_width=True)

                home_shots = shots[shots['teamId'] == home_team_id]
                away_shots = shots[shots['teamId'] == away_team_id]
                col1, col2, col3, col4 = st.columns(4)
                col1.metric("Home Shots", len(home_shots))
                col2.metric("Home On Target", len(home_shots[home_shots['isOnTarget'] == True]))
                col3.metric("Away Shots", len(away_shots))
                col4.metric("Away On Target", len(away_shots[away_shots['isOnTarget'] == True]))

                if not shots.empty:
                    st.subheader("xG Flow")
                    sorted_shots = shots.sort_values('min')
                    home_xg_cum, away_xg_cum, minutes = [], [], []
                    hxg, axg = 0, 0
                    for _, s in sorted_shots.iterrows():
                        xg = s.get('expectedGoals', 0) or 0
                        if s['teamId'] == home_team_id:
                            hxg += xg
                        else:
                            axg += xg
                        home_xg_cum.append(hxg)
                        away_xg_cum.append(axg)
                        minutes.append(s['min'])

                    fig_xg = go.Figure()
                    fig_xg.add_trace(go.Scatter(x=minutes, y=home_xg_cum, mode='lines+markers',
                                                name='Home', line=dict(color='#3b82f6', width=2)))
                    fig_xg.add_trace(go.Scatter(x=minutes, y=away_xg_cum, mode='lines+markers',
                                                name='Away', line=dict(color='#ef4444', width=2)))
                    fig_xg.update_layout(title="Cumulative xG", xaxis_title="Minute", yaxis_title="xG", height=350)
                    st.plotly_chart(fig_xg, use_container_width=True)

        with tab3:
            st.subheader("Player Stats")
            players = to_df(api_get(f"/matches/{match_id}/players"))
            if not players.empty and match_info:
                home_players = players[players['teamId'] == match_info.get('homeTeamId')]
                away_players = players[players['teamId'] == match_info.get('awayTeamId')]

                col1, col2 = st.columns(2)
                with col1:
                    st.write(f"**{match_info['homeTeamName']}**")
                    if home_players.empty:
                        st.write("No player data")
                    for _, p in home_players.iterrows():
                        if p['stats']:
                            try:
                                stats_list = json.loads(p['stats'])
                                for stat_group in stats_list:
                                    if stat_group.get('key') == 'top_stats':
                                        top = stat_group.get('stats', {})
                                        rating = top.get('FotMob rating', {}).get('stat', {}).get('value', 'N/A')
                                        goals = top.get('Goals', {}).get('stat', {}).get('value', 0)
                                        assists = top.get('Assists', {}).get('stat', {}).get('value', 0)
                                        xg = top.get('Expected goals (xG)', {}).get('stat', {}).get('value', 0)
                                        mins = top.get('Minutes played', {}).get('stat', {}).get('value', 0)
                                        st.write(f"**{p['playerName']}** ({p.get('shirtNumber', '')}) - ⭐{rating} | {goals}G {assists}A | xG:{xg} | {mins}'")
                                        break
                            except json.JSONDecodeError:
                                pass

                with col2:
                    st.write(f"**{match_info['awayTeamName']}**")
                    if away_players.empty:
                        st.write("No player data")
                    for _, p in away_players.iterrows():
                        if p['stats']:
                            try:
                                stats_list = json.loads(p['stats'])
                                for stat_group in stats_list:
                                    if stat_group.get('key') == 'top_stats':
                                        top = stat_group.get('stats', {})
                                        rating = top.get('FotMob rating', {}).get('stat', {}).get('value', 'N/A')
                                        goals = top.get('Goals', {}).get('stat', {}).get('value', 0)
                                        assists = top.get('Assists', {}).get('stat', {}).get('value', 0)
                                        xg = top.get('Expected goals (xG)', {}).get('stat', {}).get('value', 0)
                                        mins = top.get('Minutes played', {}).get('stat', {}).get('value', 0)
                                        st.write(f"**{p['playerName']}** ({p.get('shirtNumber', '')}) - ⭐{rating} | {goals}G {assists}A | xG:{xg} | {mins}'")
                                        break
                            except json.JSONDecodeError:
                                pass
            else:
                st.info("No player statistics available. Match details may not have been synced yet.")

        with tab4:
            st.subheader("Match Events")
            events = to_df(api_get(f"/matches/{match_id}/events"))
            if not events.empty:
                events = events[events['type'].isin(['Goal', 'Card', 'Substitution'])]
                for _, ev in events.iterrows():
                    minute = f"{ev['time']}'"
                    if ev.get('overloadTime'):
                        minute += f"+{ev['overloadTime']}"
                    side = "🔵" if ev.get('isHome') else "🔴"
                    if ev['type'] == 'Goal':
                        st.write(f"⚽ **{minute}** {side} **{ev.get('playerName', '')}**")
                    elif ev['type'] == 'Card':
                        card = "🟨" if ev.get('cardType') == 'Yellow' else "🟥"
                        st.write(f"{card} **{minute}** {side} {ev.get('playerName', '')}")
                    elif ev['type'] == 'Substitution':
                        st.write(f"🔄 **{minute}** {side} {ev.get('playerName', '')}")

# ========== PLAYER STATS ==========
elif page == "👤 Player Stats":
    st.title("👤 Player Season Stats")

    stat_names = api_get("/stats/player-stat-names")
    if not stat_names:
        st.warning("No player stats. Run sync first.")
    else:
        col1, col2 = st.columns(2)
        with col1:
            x_stat = st.selectbox("X-axis stat", stat_names, key='x_stat')
        with col2:
            y_stat = st.selectbox("Y-axis stat", stat_names, index=min(1, len(stat_names)-1), key='y_stat')

        top_n = st.slider("Number of top players", 5, 50, 20)

        x_data = to_df(api_get(f"/stats/players/{x_stat}"))
        y_data = to_df(api_get(f"/stats/players/{y_stat}"))

        if not x_data.empty and not y_data.empty:
            x_data = x_data[x_data['rank'] <= top_n]
            y_data = y_data[y_data['rank'] <= top_n]
            merged = pd.merge(x_data, y_data, on=['playerId', 'playerName'], suffixes=('_x', '_y'))

            if not merged.empty:
                fig = px.scatter(merged, x='value_x', y='value_y',
                               hover_name='playerName', hover_data=['teamName_x'],
                               title=f"{x_stat} vs {y_stat}",
                               labels={'value_x': x_stat, 'value_y': y_stat, 'teamName_x': 'Team'},
                               text='playerName', height=600)
                fig.update_traces(textposition='top center', textfont_size=9)
                fig.update_layout(uniformtext_minsize=8, uniformtext_mode='hide')
                st.plotly_chart(fig, use_container_width=True)

                median_x = merged['value_x'].median()
                median_y = merged['value_y'].median()
                top_right = merged[(merged['value_x'] > median_x) & (merged['value_y'] > median_y)]
                if not top_right.empty:
                    st.subheader("🌟 Top performers (upper-right quadrant)")
                    top_display = top_right[['playerName', 'teamName_x', 'value_x', 'value_y']].rename(
                        columns={'teamName_x': 'Team', 'value_x': x_stat, 'value_y': y_stat})
                    st.dataframe(top_display, use_container_width=True, hide_index=True)

        st.divider()
        st.subheader("📋 Stat Leaderboard")
        selected_stat = st.selectbox("Select stat", stat_names, key='leaderboard_stat')
        leaderboard = to_df(api_get(f"/stats/players/{selected_stat}"))

        if not leaderboard.empty:
            fig_bar = px.bar(leaderboard.head(15), x='playerName', y='value',
                            color='teamName', title=f"Top 15 - {selected_stat}",
                            labels={'playerName': 'Player', 'value': 'Value'})
            st.plotly_chart(fig_bar, use_container_width=True)
            st.dataframe(leaderboard, use_container_width=True, hide_index=True)

# ========== TEAM STATS ==========
elif page == "🏟️ Team Stats":
    st.title("🏟️ Team Season Stats")

    stat_names = api_get("/stats/team-stat-names")
    if not stat_names:
        st.warning("No team stats. Run sync first.")
    else:
        col1, col2 = st.columns(2)
        with col1:
            x_stat = st.selectbox("X-axis stat", stat_names, key='team_x')
        with col2:
            y_stat = st.selectbox("Y-axis stat", stat_names, index=min(1, len(stat_names)-1), key='team_y')

        x_data = to_df(api_get(f"/stats/teams/{x_stat}"))
        y_data = to_df(api_get(f"/stats/teams/{y_stat}"))

        if not x_data.empty and not y_data.empty:
            merged = pd.merge(x_data, y_data, on='teamId', suffixes=('_x', '_y'))

            if not merged.empty:
                fig = px.scatter(merged, x='value_x', y='value_y',
                               hover_name='teamName_x',
                               title=f"{x_stat} vs {y_stat}",
                               labels={'value_x': x_stat, 'value_y': y_stat},
                               text='teamName_x', height=600)
                fig.update_traces(textposition='top center', textfont_size=11, marker=dict(size=15))
                st.plotly_chart(fig, use_container_width=True)

                median_x = merged['value_x'].median()
                median_y = merged['value_y'].median()
                top_right = merged[(merged['value_x'] > median_x) & (merged['value_y'] > median_y)]
                if not top_right.empty:
                    st.subheader("🌟 Best performers (upper-right)")
                    st.dataframe(top_right[['teamName_x', 'value_x', 'value_y']].rename(
                        columns={'teamName_x': 'Team', 'value_x': x_stat, 'value_y': y_stat}),
                        use_container_width=True, hide_index=True)

        st.divider()
        st.subheader("🕸️ Team Comparison Radar")

        all_teams = to_df(api_get("/stats/teams/" + stat_names[0])) if stat_names else pd.DataFrame()
        if not all_teams.empty:
            team_names = all_teams['teamName'].tolist()
            selected_teams = st.multiselect("Select teams to compare", team_names, default=team_names[:3])

            if selected_teams and len(stat_names) >= 3:
                radar_stats = st.multiselect("Select stats for radar", stat_names, default=stat_names[:6])

                if radar_stats:
                    fig = go.Figure()
                    for team in selected_teams:
                        values = []
                        for stat in radar_stats:
                            team_data = to_df(api_get(f"/stats/teams/{stat}"))
                            match = team_data[team_data['teamName'] == team]
                            values.append(float(match.iloc[0]['value']) if not match.empty else 0)
                        values.append(values[0])
                        fig.add_trace(go.Scatterpolar(
                            r=values, theta=radar_stats + [radar_stats[0]],
                            fill='toself', name=team
                        ))
                    fig.update_layout(polar=dict(radialaxis=dict(visible=True)), showlegend=True, title="Team Comparison")
                    st.plotly_chart(fig, use_container_width=True)

# ========== SYNC DATA ==========
elif page == "🔄 Sync Data":
    st.title("🔄 Sync Data from FotMob")

    st.info("Data is synced from the FotMob API. The backend automatically syncs standings and matches every 5 minutes.")

    col1, col2 = st.columns(2)

    with col1:
        st.subheader("Manual Sync")
        if st.button("🔄 Full Sync", type="primary"):
            with st.spinner("Starting full sync..."):
                result = api_post("/sync/full")
                if result:
                    st.success("Full sync started!")

        if st.button("📊 Sync Standings"):
            with st.spinner("Syncing standings..."):
                result = api_post("/sync/standings")
                if result:
                    st.success("Standings synced!")

        if st.button("⚽ Sync Matches"):
            with st.spinner("Syncing matches..."):
                result = api_post("/sync/matches")
                if result:
                    st.success("Matches synced!")

        if st.button("📋 Sync All Match Details"):
            with st.spinner("Syncing match details..."):
                result = api_post("/sync/all-match-details")
                if result:
                    st.success("Match detail sync started!")

        if st.button("📈 Sync Season Stats"):
            with st.spinner("Syncing season stats..."):
                result = api_post("/sync/season-stats")
                if result:
                    st.success("Season stats sync started!")

    with col2:
        st.subheader("Database Status")
        dashboard = api_get("/stats/dashboard")
        if dashboard:
            st.metric("Teams", dashboard.get("totalTeams", 0))
            st.metric("Matches", dashboard.get("totalMatches", 0))
            st.metric("Shots", dashboard.get("totalShots", 0))
            st.metric("Players (in matches)", dashboard.get("totalPlayers", 0))
            st.metric("Standings", dashboard.get("totalStandings", 0))
            st.metric("Player Season Stats", dashboard.get("totalPlayerStats", 0))
            st.metric("Team Season Stats", dashboard.get("totalTeamStats", 0))
