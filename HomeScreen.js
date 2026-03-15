import React from 'react';
import { StyleSheet, Text, View, ScrollView, TouchableOpacity, Image, Alert } from 'react-native';
import { CV_DATA } from './cvData';

// Đảm bảo bạn đã có file avatar.png trong thư mục assets
const LOCAL_AVATAR = require('./assets/avatar.jpg');

const BLUE_MAIN = '#2563eb';
const BLUE_BG = '#eff6ff';

export default function HomeScreen() {

  const showDetail = (title, detail) => {
    Alert.alert(title, detail, [{ text: "Đóng", style: "cancel" }]);
  };

  return (
    <ScrollView style={styles.container} showsVerticalScrollIndicator={false}>
      <View style={styles.header}>
        {/* PHẦN ĐÃ SỬA: Thay placeholder bằng Image thực tế */}
        <Image
          source={LOCAL_AVATAR}
          style={styles.avatarImage}
        />
        <Text style={styles.name}>{CV_DATA.name}</Text>
        <Text style={styles.title}>{CV_DATA.title}</Text>
      </View>

      <View style={styles.body}>
        {/* Giới thiệu */}
        <Text style={styles.sectionTitle}>Giới thiệu</Text>
        <Text style={styles.text}>{CV_DATA.about}</Text>

        {/* Dự án - Có tương tác bấm */}
        <Text style={styles.sectionTitle}>Dự án tiêu biểu</Text>
        {CV_DATA.projects.map(item => (
          <TouchableOpacity
            key={item.id}
            style={styles.card}
            onPress={() => showDetail(item.name, item.detail)}
          >
            <View style={styles.blueDot} />
            <View style={{ flex: 1 }}>
              <Text style={styles.cardTitle}>{item.name}</Text>
              <Text style={styles.cardTech}>{item.tech}</Text>
              <Text style={styles.tapHint}>Bấm để xem chi tiết...</Text>
            </View>
          </TouchableOpacity>
        ))}

        {/* Hoạt động ngoại khóa */}
        <Text style={styles.sectionTitle}>Hoạt động ngoại khóa</Text>
        {CV_DATA.activities.map(act => (
          <View key={act.id} style={styles.activityCard}>
            <Text style={styles.actName}>{act.name}</Text>
            <Text style={styles.actRole}>{act.role}</Text>
            <Text style={styles.text}>{act.desc}</Text>
          </View>
        ))}
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f8fafc' },
  header: { padding: 40, backgroundColor: '#fff', alignItems: 'center', borderBottomLeftRadius: 30, borderBottomRightRadius: 30, elevation: 4 },

  // STYLE MỚI cho ảnh đại diện
  avatarImage: {
    width: 100,
    height: 100,
    borderRadius: 50,
    borderWidth: 3,
    borderColor: BLUE_MAIN,
    marginBottom: 15
  },

  name: { fontSize: 20, fontWeight: 'bold', color: '#1e293b' },
  title: { fontSize: 14, color: BLUE_MAIN, fontWeight: '600', marginTop: 5 },
  body: { padding: 20 },
  sectionTitle: { fontSize: 18, fontWeight: 'bold', color: '#1e3a8a', marginTop: 20, marginBottom: 12 },
  text: { color: '#64748b', lineHeight: 22 },
  card: { backgroundColor: '#fff', padding: 15, borderRadius: 12, marginBottom: 12, flexDirection: 'row', alignItems: 'center', elevation: 2 },
  blueDot: { width: 4, height: 40, backgroundColor: BLUE_MAIN, borderRadius: 2, marginRight: 15 },
  cardTitle: { fontWeight: 'bold', color: '#1e293b', fontSize: 16 },
  cardTech: { color: BLUE_MAIN, fontSize: 12, marginVertical: 4 },
  tapHint: { fontSize: 11, color: '#94a3b8', fontStyle: 'italic' },
  activityCard: { backgroundColor: BLUE_BG, padding: 15, borderRadius: 12, marginBottom: 12, borderLeftWidth: 4, borderLeftColor: BLUE_MAIN },
  actName: { fontWeight: 'bold', color: '#1e3a8a' },
  actRole: { fontSize: 13, color: BLUE_MAIN, marginBottom: 5 }
});