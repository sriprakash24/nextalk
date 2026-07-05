import Navbar from './Navbar';
import Sidebar from './Sidebar';
import ChatWindow from '../chat/ChatWindow';

const MainLayout = () => {
  return (
    <div className="h-screen flex flex-col">
      <Navbar />
      <div className="flex-1 flex overflow-hidden">
        <Sidebar />
        <ChatWindow />
      </div>
    </div>
  );
};

export default MainLayout;
