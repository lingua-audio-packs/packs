import json,re,html,sys
from html.parser import HTMLParser
class P(HTMLParser):
    def __init__(s):
        super().__init__(convert_charrefs=True);s.b=[];s.cur=None;s.pre=False;s.li=False;s.tbl=0;s.row=None
    def flush(s):
        if s.cur is not None:
            t=re.sub(r'[ \t\r\n]+',' ',s.cur['text']).strip()
            if t: s.cur['text']=t;s.b.append(s.cur)
            s.cur=None
    def handle_starttag(s,tag,a):
        a=dict(a)
        if tag=='pre': s.flush();s.pre=True;s.cur={'type':'code','text':''}
        elif tag in('p','h3','h4','h5'): s.flush();s.cur={'type':'lead' if (tag=='p' and 'lead' in a.get('class','')) else ('heading' if tag!='p' else 'p'),'text':''}
        elif tag=='li': s.flush();s.cur={'type':'bullet','text':''}
        elif tag=='br' and s.cur is not None and not s.pre: s.cur['text']+=' '
        elif tag=='tr': s.flush();s.row=[]
        elif tag in('td','th') and s.row is not None: s.cur={'type':'cell','text':''}
        elif tag in('b','strong') and s.cur is not None and not s.pre: s.cur['text']+=''
        elif s.cur is None and tag in ('div','span'): s.cur={'type':'p','text':''}
    def handle_endtag(s,tag):
        if tag=='pre':
            if s.cur: s.cur['text']=s.cur['text'].strip('\n');s.b.append(s.cur)
            s.cur=None;s.pre=False
        elif tag in('p','h3','h4','h5','li','div'): s.flush()
        elif tag in('td','th') and s.row is not None and s.cur:
            s.row.append(re.sub(r'\s+',' ',s.cur['text']).strip());s.cur=None
        elif tag=='tr':
            if s.row: s.b.append({'type':'table_row','cells':s.row})
            s.row=None
    def handle_data(s,d):
        if s.cur is None: s.cur={'type':'p','text':''}
        s.cur['text']+=d
def blocks(h):
    p=P();p.feed(h);p.flush();return p.b
if __name__=='__main__':
    d=json.load(open('/tmp/content.json'));out=[];nb=0;codes=0;bad=0
    for st in d:
        for t in st['topics']:
            bl=blocks(t['en']);ar=blocks(t.get('arx',''))
            for b in bl:
                if b['type']=='code':
                    codes+=1
                    if len(b['text'])>70 and '\n' not in b['text']: bad+=1
            nb+=len(bl)
            out.append({'stage':st['id'],'_k':t.get('_k'),'title':t['t'],'title_ar':t['ar'],'blocks':bl,'arabic_summary_blocks':ar,'code_example':t.get('code','')})
    json.dump(out,open('/tmp/content_blocks.json','w'),ensure_ascii=False)
    print('topics',len(out),'blocks',nb,'code blocks',codes,'flat long code',bad)
